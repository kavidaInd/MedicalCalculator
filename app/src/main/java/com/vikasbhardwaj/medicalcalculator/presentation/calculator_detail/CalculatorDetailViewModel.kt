package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Interpretation
import com.vikasbhardwaj.medicalcalculator.data.repository.BookmarkRepository
import com.vikasbhardwaj.medicalcalculator.data.repository.MedicalCalculatorRepositoryImpl
import com.vikasbhardwaj.medicalcalculator.domain.util.DataError
import com.vikasbhardwaj.medicalcalculator.domain.util.Result
import com.vikasbhardwaj.medicalcalculator.presentation.util.convertToBaseUnit
import com.vikasbhardwaj.medicalcalculator.presentation.util.sanitize
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class CalculatorDetailViewModel @Inject constructor(
    private val repository: MedicalCalculatorRepositoryImpl,
    private val bookmarkRepository: BookmarkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorDetailUiState())
    val uiState = _uiState.asStateFlow()

    fun updateInput(fieldName: String, value: String, optionsValue: Map<String, Int>? = null) {
        val sanitized = sanitize(fieldName)
        Timber.d("Updating input - Field: $fieldName -> sanitized: $sanitized, Value: $value")

        val numericValue = when {
            optionsValue != null -> optionsValue[value] ?: value
            value.toIntOrNull() != null -> value.toInt()
            else -> value
        }

        _uiState.update { state ->
            val updatedInputs = state.inputs.toMutableMap().apply {
                put(sanitized, numericValue.toString())
            }

            state.copy(inputs = updatedInputs)
        }
    }


    fun updateMultiSelectInput(fieldName: String, selectedOptions: List<String>) {
        val sanitized = sanitize(fieldName)
        Timber.d("Updating multi-select input - Field: $fieldName -> sanitized: $sanitized, Values: $selectedOptions")

        _uiState.update { state ->
            val updated = state.multiSelectInputs.toMutableMap().apply {
                put(sanitized, selectedOptions)
            }
            state.copy(multiSelectInputs = updated)
        }
    }


    fun updateRepeatableInput(fieldName: String, value: List<Map<String, String>>) {
        val sanitized = sanitize(fieldName)
        _uiState.update { state ->
            val updated = state.repeatableInputs.toMutableMap().apply {
                put(sanitized, value)
            }
            state.copy(repeatableInputs = updated)
        }
    }

    fun updateRepeatableUnits(fieldName: String, unitList: List<Map<String, String>>) {
        val sanitized = sanitize(fieldName)
        _uiState.update { state ->
            val updated = state.repeatableSelectedUnits.toMutableMap().apply {
                put(sanitized, unitList)
            }
            state.copy(repeatableSelectedUnits = updated)
        }
    }


    fun updateSelectedUnit(fieldName: String, unit: String) {
        val sanitized = sanitize(fieldName)
        if (sanitized.isBlank() || unit.isBlank()) {
            Timber.e("Invalid fieldName or unit. FieldName: $fieldName, Unit: $unit")
            return
        }

        Timber.d("Updating selected unit - Field: $fieldName -> sanitized: $sanitized, Unit: $unit")

        _uiState.update { state ->
            val updatedUnits = state.selectedUnits.toMutableMap().apply {
                put(sanitized, unit)
            }
            state.copy(selectedUnits = updatedUnits)
        }
    }


    fun fetchCalculatorDetails(id: String) {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            repository.getCalculatorDetails(id).collect { result ->
                when (result) {
                    is Result.Success -> initializeCalculatorState(result.data)
                    is Result.Error -> handleError(DataError.Network.SERVER_ERROR)
                }
            }
        }
    }

    private fun initializeCalculatorState(calculatorDetail: CalculatorDetail) {
        val defaultUnits = calculatorDetail.fields.associate { field ->
            sanitize(field.name) to (field.unit?.firstOrNull() ?: "")
        }

        val baseUnits = calculatorDetail.fields
            .associate { sanitize(it.name) to it.baseUnit }
            .filterValues { it != null }
            .mapValues { it.value!! }
            .toMutableMap()

        // Sanitize result key
        baseUnits["result"] = calculatorDetail.resultUnit

        val defaultInputs = calculatorDetail.fields.associate { field ->
            val sanitizedName = sanitize(field.name)
            sanitizedName to when (field.type) {
                "radio" -> field.options?.firstOrNull().orEmpty()
                "select" -> field.optionsValue?.entries?.firstOrNull()?.value?.toString().orEmpty()
                "switch" -> field.optionsValue?.get("false")?.toString() ?: "0"
                else -> ""
            }
        }

        _uiState.update {
            it.copy(
                calculatorDetail = calculatorDetail,
                inputs = defaultInputs,
                selectedUnits = defaultUnits,
                baseUnits = baseUnits,
                isLoading = false
            )
        }

        Timber.d("Calculator state initialized with default inputs: $defaultInputs")

        observeBookmarkStatus(calculatorDetail.id)

    }

    private fun handleError(error: DataError) {
        _uiState.update {
            it.copy(
                errorMessage = "An unexpected error occurred",
                isLoading = false
            )
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun calculateResult() {
        val state = _uiState.value

        if (!validateInputs(state.inputs, state.calculatorDetail?.fields ?: emptyList())) {
            Timber.e("Some inputs are blank or invalid: ${state.inputs}")
            return
        }


        try {
            val calculatorDetail = state.calculatorDetail
            if (calculatorDetail == null) {
                Timber.e("Calculator details are missing!")
                _uiState.update { it.copy(result = "Error in calculation", interpretation = null) }
                return
            }

            Timber.d("Inputs before conversion: ${state.inputs}")
            val convertedInputs = convertInputs(state)
            Timber.d("Converted inputs: $convertedInputs")

            val parser = CustomPathParser()
            val result = parser.parseAndEvaluate(calculatorDetail.formula, convertedInputs)

            Timber.d("Raw calculation result: $result")

            val finalResult = if (!result.isFinite()) {
                Timber.e("Result is not finite: $result")
                "Error in calculation"
            } else {
                "%.2f".format(result) + " ${calculatorDetail.resultUnit}"
            }

            val interpretation = getInterpretation(result)

            Timber.d("Final result: $finalResult, Interpretation: $interpretation")

            _uiState.update { it.copy(result = finalResult, interpretation = interpretation) }

        } catch (e: Exception) {
            Timber.e(e, "Exception in calculation")
            _uiState.update { it.copy(result = "Error in calculation", interpretation = null) }
        }
    }

    private fun validateInputs(
        inputs: Map<String, Any?>,
        fields: List<Field>
    ): Boolean {
        return fields.all { field ->
            val key = sanitize(field.name)

            // If field is conditionally hidden, skip validation
            if (!field.isVisibleBasedOn(inputs)) return@all true

            when (val value = inputs[key]) {
                null -> false
                is String -> value.isNotBlank()
                is List<*> -> value.isNotEmpty() && value.all { it.toString().isNotBlank() }
                else -> true
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun convertInputs(state: CalculatorDetailUiState): Map<String, Any> {
        val convertedInputs = state.inputs.mapNotNull { (key, value) ->
            val sanitizedKey = sanitize(key)

            val field = state.calculatorDetail?.fields?.find { sanitize(it.name) == sanitizedKey }
                ?: return@mapNotNull null

            if (field.type == "label") return@mapNotNull null

            when (field.type) {
                "radio" -> sanitizedKey to value.lowercase()
                "select" -> sanitizedKey to value.toDouble()
                "switch" -> {
                    val stringValue = value.toString()
                    val mappedOption = field.optionsValue?.get(stringValue)
                    val switchValue = mappedOption?.toString()?.toDoubleOrNull()
                        ?: when (stringValue.lowercase()) {
                            "true" -> 1.0
                            else -> 0.0
                        }

                    Timber.d(
                        "Processing switch field: $key | Raw value: $value | String value: $stringValue | " +
                                "Mapped option: $mappedOption | Final switchValue: $switchValue"
                    )

                    sanitizedKey to switchValue
                }
                "date" -> {
                    try {
                        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
                        val parsedDate = LocalDate.parse(value, formatter)
                        val epochMillis = parsedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
                        sanitizedKey to epochMillis.toDouble()
                    } catch (e: Exception) {
                        Timber.e(e, "Invalid date format for field: $key, value: $value")
                        return@mapNotNull null
                    }
                }
                else -> {
                    val numericValue = value.toDoubleOrNull()
                    if (numericValue == null) {
                        Timber.e("Invalid numeric input for field: $key, value: $value")
                        return@mapNotNull null
                    }

                    val unit = state.selectedUnits[key]
                    val baseUnit = state.baseUnits[key]
                    val conversionFactor = field.conversionFactor

                    if (unit.isNullOrBlank() || baseUnit.isNullOrBlank()) {
                        Timber.w("Missing unit or base unit for field: $key, using raw value.")
                        sanitizedKey to numericValue
                    } else {
                        try {
                            val convertedValue = convertToBaseUnit(numericValue, unit, baseUnit, conversionFactor)
                            sanitizedKey to convertedValue
                        } catch (e: Exception) {
                            Timber.e(e, "Failed to convert value for field: $key from $unit to $baseUnit")
                            sanitizedKey to numericValue
                        }
                    }
                }
            }
        }.toMap().toMutableMap()

        state.multiSelectInputs.forEach { (key, selectedList) ->
            val sanitizedKey = sanitize(key)
            convertedInputs[sanitizedKey] = selectedList.joinToString(",")
        }

        state.repeatableInputs.forEach { (groupName, groupEntries) ->
            groupEntries.forEachIndexed { index, entry ->
                entry.forEach { (fieldName, value) ->
                    val fullKey = "${groupName}_${index}_$fieldName"
                    val sanitizedKey = sanitize(fullKey)
                    val numericValue = value.toDoubleOrNull()
                    if (numericValue != null) {
                        convertedInputs[sanitizedKey] = numericValue
                    }
                }
            }
        }

        return convertedInputs
    }


    private fun getInterpretation(result: Double): Interpretation? {
        return _uiState.value.calculatorDetail?.interpretations?.find { result >= it.min && result < it.max }
    }

    private fun observeBookmarkStatus(calculatorId: String) {
        Timber.d("Observing bookmark status for calculatorId: $calculatorId")
        viewModelScope.launch {
            bookmarkRepository.isBookmarkedFlow(calculatorId).collect { isBookmarked ->
                _uiState.update { it.copy(isBookmarked = isBookmarked) }
            }
        }
    }

    fun toggleBookmark() {
        val calculator = _uiState.value.calculatorDetail ?: return
        viewModelScope.launch {
            if (_uiState.value.isBookmarked) {
                bookmarkRepository.removeBookmark(calculator.id)
            } else {
                bookmarkRepository.addBookmark(calculator)
            }
            observeBookmarkStatus(calculator.id) // Refresh bookmark status
        }
    }

}