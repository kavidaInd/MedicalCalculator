package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Interpretation
import com.vikasbhardwaj.medicalcalculator.data.repository.BookmarkRepository
import com.vikasbhardwaj.medicalcalculator.data.repository.MedicalCalculatorRepositoryImpl
import com.vikasbhardwaj.medicalcalculator.domain.util.DataError
import com.vikasbhardwaj.medicalcalculator.domain.util.Result
import com.vikasbhardwaj.medicalcalculator.presentation.util.convertToBaseUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class CalculatorDetailViewModel @Inject constructor(
    private val repository: MedicalCalculatorRepositoryImpl,
    private val bookmarkRepository: BookmarkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorDetailUiState())
    val uiState = _uiState.asStateFlow()

    fun updateInput(fieldName: String, value: String, optionsValue: Map<String, Int>? = null) {
        Timber.d("Updating input - Field: $fieldName, Value: $value")

        val numericValue = when {
            optionsValue != null -> optionsValue[value] ?: value // Convert from optionsValue
            value.toIntOrNull() != null -> value.toInt() // Direct numeric input
            else -> value // Default to string
        }

        _uiState.update { state ->
            state.copy(inputs = state.inputs.toMutableMap().apply { put(fieldName, numericValue.toString()) })
        }
    }

    fun updateSelectedUnit(fieldName: String, unit: String) {
        if (fieldName.isBlank() || unit.isBlank()) {
            Timber.e("Invalid fieldName or unit. FieldName: $fieldName, Unit: $unit")
            return
        }

        _uiState.update { state ->
            val updatedUnits = state.selectedUnits.toMutableMap().apply {
                put(fieldName, unit)
            }
            state.copy(selectedUnits = updatedUnits)
        }
        Timber.d("Unit updated. FieldName: $fieldName, Unit: $unit")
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
        val defaultUnits = calculatorDetail.fields.associate { it.name to it.unit.first() }
        val baseUnits = calculatorDetail.fields.associate { it.name to it.baseUnit }.toMutableMap()
        baseUnits["result"] = calculatorDetail.resultUnit

        // Initialize inputs with first radio/select option if available, and fetch numeric value from optionsValue
        val defaultInputs = calculatorDetail.fields.associate { field ->
            field.name to when (field.type) {
                "radio" -> field.options?.firstOrNull().orEmpty()
                "select" -> field.optionsValue?.entries?.firstOrNull()?.value?.toString().orEmpty()
                "switch" -> field.optionsValue?.get("false")?.toString() ?: "0" // Default to false value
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
    }

    private fun handleError(error: DataError) {
        _uiState.update {
            it.copy(
                errorMessage = "An unexpected error occurred",
                isLoading = false
            )
        }
    }

    fun calculateResult() {
        val state = _uiState.value

        if (!validateInputs(state.inputs)) {
            Timber.e("Some inputs are blank: ${state.inputs}")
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

    private fun validateInputs(inputs: Map<String, String>): Boolean {
        return inputs.values.none { it.isBlank() }
    }

    private fun convertInputs(state: CalculatorDetailUiState): Map<String, Any> {
        return state.inputs.mapNotNull { (key, value) ->
            val sanitizedKey = key.trim().replace(Regex("[^A-Za-z0-9_]"), "_").lowercase()

            val field = state.calculatorDetail?.fields?.find { it.name.equals(key, ignoreCase = true) }
                ?: return@mapNotNull null

            when (field.type) {
                "radio" -> sanitizedKey to value.lowercase()
                "select" -> sanitizedKey to value.toDouble()
                "switch" -> {
                    val switchValue = field.optionsValue?.get(value)?.toDouble() ?: if (value.lowercase() == "true") 1 else 0
                    sanitizedKey to switchValue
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
                        Timber.w("Missing unit or base unit for field: $key, using default value.")
                        return@mapNotNull sanitizedKey to numericValue
                    }

                    try {
                        val convertedValue = convertToBaseUnit(numericValue, unit, baseUnit, conversionFactor)
                        sanitizedKey to convertedValue
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to convert value for field: $key from $unit to $baseUnit")
                        sanitizedKey to numericValue
                    }
                }
            }
        }.toMap()
    }

    private fun getInterpretation(result: Double): Interpretation? {
        return _uiState.value.calculatorDetail?.interpretations?.find { result >= it.min && result < it.max }
    }
}
