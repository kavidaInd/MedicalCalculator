package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Interpretation
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.pow

data class CalculatorDetailUiState(
    val isLoading: Boolean = false,
    val calculatorDetail: CalculatorDetail? = null,
    val inputs: Map<String, String> = emptyMap(),
    val selectedUnits: Map<String, String> = emptyMap(),
    val baseUnits: Map<String, String> = emptyMap(),
    val result: String? = null,
    val interpretation: Interpretation? = null,
    val errorMessage: String? = null,
    val information: String? = null,
    val isBookmarked: Boolean = false,
    val multiSelectInputs: Map<String, List<String>> = emptyMap(),
    val repeatableInputs: Map<String, List<Map<String, String>>> = emptyMap(),
    val repeatableSelectedUnits: Map<String, List<Map<String, String>>> = emptyMap(),

    val showValidationErrors: Boolean = false

) {

    fun isFieldVisible(field: Field): Boolean {
        val condition = field.visibleIf ?: return true
        val sanitizedFieldName = sanitize(condition.fieldName)
        val watchedValue = inputs[sanitizedFieldName] ?: return false

        return when {
            condition.valueEquals != null -> watchedValue == condition.valueEquals
            condition.valueIn != null -> condition.valueIn.contains(watchedValue)
            condition.valueNot != null -> watchedValue != condition.valueNot
            condition.minValue != null || condition.maxValue != null -> {
                val num = watchedValue.toFloatOrNull() ?: return false
                val minPass = condition.minValue?.let { num >= it } ?: true
                val maxPass = condition.maxValue?.let { num <= it } ?: true
                minPass && maxPass
            }
            else -> true
        }
    }

    fun convertInputs(): Map<String, Any> {
        val allInputs = mutableMapOf<String, Any>()
        val detail = calculatorDetail ?: return allInputs

        for (field in detail.fields) {
            val key = sanitize(field.name)

            // Field type safety check
            if (field.type.isNullOrBlank()) {
                Timber.w("Field type is missing for ${field.name}")
                continue
            }

            if (!isFieldVisible(field)) continue

            when (field.type) {
                "text", "number", "select", "radio", "slider" -> {
                    val rawValue = inputs[key] ?: continue
                    val value = when (field.type) {
                        "number", "slider" -> {
                            val numeric = rawValue.toDoubleOrNull()
                            val unit = selectedUnits[key]
                            val base = baseUnits[key]
                            convertToBaseUnit(numeric, unit, base)
                        }
                        else -> rawValue
                    }
                    value?.let { allInputs[key] = it }
                }

                "switch" -> {
                    inputs[key]?.toBooleanStrictOrNull()?.let { allInputs[key] = it }
                }

                "date" -> {
                    val rawValue = inputs[key] ?: continue
                    val format = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                    try {
                        val date = format.parse(rawValue)
                        date?.time?.toDouble()?.let { allInputs[key] = it }
                    } catch (e: Exception) {
                        Timber.e(e, "Date parsing failed for $rawValue")
                    }
                }

                "multiselect" -> {
                    val list = multiSelectInputs[key]
                    if (!list.isNullOrEmpty()) {
                        allInputs[key] = list
                    }
                }

                "repeatable" -> {
                    val repeatableGroups = repeatableInputs[key] ?: continue
                    val unitGroups = repeatableSelectedUnits[key]
                    val resultList = mutableListOf<Map<String, Any>>()

                    repeatableGroups.forEachIndexed { index, group ->
                        val unitGroup = unitGroups?.getOrNull(index)
                        val convertedGroup = group.mapNotNull { (innerKey, rawValue) ->
                            val sanitizedInnerKey = sanitize(innerKey)
                            val numeric = rawValue.toDoubleOrNull()
                            val unit = unitGroup?.get(sanitizedInnerKey)
                            val base = baseUnits[sanitizedInnerKey]
                            val value = convertToBaseUnit(numeric, unit, base)
                            value?.let { sanitizedInnerKey to it }
                        }.toMap()
                        if (convertedGroup.isNotEmpty()) {
                            resultList.add(convertedGroup)
                        }
                    }
                    if (resultList.isNotEmpty()) {
                        allInputs[key] = resultList
                    }
                }
            }
        }

        return allInputs
    }

    fun validateInputs(): Boolean {
        val detail = calculatorDetail ?: return false
        for (field in detail.fields) {
            if (!isFieldVisible(field)) continue
            val key = sanitize(field.name)

            // Optional enhancement for future:
            // if (field.required == false) continue

            when (field.type) {
                "text", "number", "select", "radio", "slider", "date" -> {
                    if (inputs[key].isNullOrBlank()) return false
                }
                "switch" -> {
                    if (inputs[key].isNullOrBlank()) return false
                }
                "multiselect" -> {
                    if (multiSelectInputs[key].isNullOrEmpty()) return false
                }
                "repeatable" -> {
                    val groups = repeatableInputs[key] ?: return false
                    if (groups.any { group -> group.values.any { it.isBlank() } }) return false
                }
            }
        }
        return true
    }

    private fun convertToBaseUnit(value: Double?, selectedUnit: String?, baseUnit: String?): Double? {
        if (value == null || selectedUnit == null || baseUnit == null) return value
        if (selectedUnit == baseUnit) return value

        return try {
            // Very basic conversion logic — replace with a better one if needed
            val factor = getConversionFactor(selectedUnit, baseUnit)
            value * factor
        } catch (e: Exception) {
            Timber.e(e, "Unit conversion failed from $selectedUnit to $baseUnit")
            value
        }
    }

    private fun getConversionFactor(from: String, to: String): Double {
        val unitMap = mapOf(
            "cm" to 1.0,
            "m" to 100.0,
            "mm" to 0.1,
            "kg" to 1.0,
            "g" to 0.001
            // Extend as needed
        )
        val fromFactor = unitMap[from] ?: 1.0
        val toFactor = unitMap[to] ?: 1.0
        return fromFactor / toFactor
    }

    fun getResultText(): String {
        val raw = result?.toDoubleOrNull()
        return if (raw == null || !raw.isFinite()) {
            "Error in calculation"
        } else {
            "%.2f".format(raw) + (calculatorDetail?.resultUnit?.let { " $it" } ?: "")
        }
    }

    private fun sanitize(name: String): String {
        return name.trim().replace(Regex("[^A-Za-z0-9_]"), "_").lowercase()
    }
}
