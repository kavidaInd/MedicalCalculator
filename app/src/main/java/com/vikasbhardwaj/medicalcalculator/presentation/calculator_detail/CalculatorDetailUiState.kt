package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Interpretation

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
    // New additions:
    val multiSelectInputs: Map<String, List<String>> = emptyMap(),
    val repeatableInputs: Map<String, List<Map<String, String>>> = emptyMap(),
    val repeatableSelectedUnits: Map<String, List<Map<String, String>>> = emptyMap()
) {
    /**
     * Check whether a field should be visible based on its `visibleIf` condition.
     */
    fun isFieldVisible(field: Field): Boolean {
        val condition = field.visibleIf ?: return true

        // Sanitize the field name used in the condition
        val sanitizedFieldName = condition.fieldName.trim()
            .replace(Regex("[^A-Za-z0-9_]"), "_")
            .lowercase()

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
}

