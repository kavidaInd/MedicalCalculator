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

    fun updateInput(fieldName: String, value: String) {
        Timber.d("Updating input - Field: $fieldName, Value: $value")
        _uiState.update { state ->
            state.copy(inputs = state.inputs.toMutableMap().apply { put(fieldName, value) })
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

        // Initialize inputs with first radio option if available
        val defaultInputs = calculatorDetail.fields.associate { field ->
            field.name to when (field.type) {
                "radio" -> field.options?.firstOrNull().orEmpty() // First option as default
                "switch" -> "false"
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

        // Check if inputs are valid
        if (!validateInputs(state.inputs)) {
            Timber.e("Some inputs are blank: ${state.inputs}")
            return
        }

        try {
            // Ensure calculatorDetail is not null
            val calculatorDetail = state.calculatorDetail
            if (calculatorDetail == null) {
                Timber.e("Calculator details are missing!")
                _uiState.update { it.copy(result = "Error in calculation", interpretation = null) }
                return
            }

            // Log before input conversion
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

            // Log final result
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
                "radio" -> {
                    sanitizedKey to value.lowercase()
                }
                "switch" -> {
                    sanitizedKey to if (value.lowercase() == "true") 1 else 0
                }
                else -> {
                    val numericValue = value.toDoubleOrNull() ?: return@mapNotNull null
                    val unit = state.selectedUnits[key] ?: return@mapNotNull null
                    val baseUnit = state.baseUnits[key] ?: return@mapNotNull null
                    val convertedValue = convertToBaseUnit(numericValue, unit, baseUnit)
                    sanitizedKey to convertedValue
                }
            }
        }.toMap()
    }

    private fun getInterpretation(result: Double): Interpretation? {
        return _uiState.value.calculatorDetail?.interpretations?.find { result >= it.min && result < it.max }
    }

    fun observeBookmarkStatus(calculatorId: String) {
        viewModelScope.launch {
            bookmarkRepository.isBookmarkedFlow(calculatorId).collect { isBookmarked ->
                _uiState.update { it.copy(isBookmarked = isBookmarked) }
            }
        }
    }

    fun toggleBookmark() {
        val calculator = _uiState.value.calculatorDetail ?: return
        viewModelScope.launch {
            if (_uiState.value.isBookmarked) bookmarkRepository.removeBookmark(calculator.id)
            else bookmarkRepository.addBookmark(calculator)
            _uiState.update { it.copy(isBookmarked = !_uiState.value.isBookmarked) }
        }
    }
}
