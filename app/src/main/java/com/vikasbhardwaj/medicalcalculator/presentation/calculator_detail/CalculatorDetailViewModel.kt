package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.data.repository.MedicalCalculatorRepositoryImpl
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Interpretation
import com.vikasbhardwaj.medicalcalculator.data.repository.BookmarkRepository
import com.vikasbhardwaj.medicalcalculator.domain.util.DataError
import com.vikasbhardwaj.medicalcalculator.domain.util.Result
import com.vikasbhardwaj.medicalcalculator.presentation.util.convertToBaseUnit
import com.vikasbhardwaj.medicalcalculator.presentation.util.toNetworkErrorMessageId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mariuszgromada.math.mxparser.Argument
import org.mariuszgromada.math.mxparser.Expression
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class CalculatorDetailViewModel @Inject constructor(
    private val repository: MedicalCalculatorRepositoryImpl,
    private val bookmarkRepository: BookmarkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorDetailUiState())
    val uiState = _uiState.asStateFlow()

    fun fetchCalculatorDetails(id: String) {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            repository.getCalculatorDetails(id).collect { result ->
                when (result) {
                    is Result.Success -> {
                        val calculatorDetail = result.data
                        val defaultUnits = calculatorDetail.fields.associate { it.name to it.unit.first() }
                        val baseUnits = calculatorDetail.fields.associate { it.name to it.baseUnit }
                            .toMutableMap()

                        // Ensure result unit is included in base units
                        baseUnits["result"] = calculatorDetail.resultUnit

                        _uiState.update {
                            it.copy(
                                calculatorDetail = calculatorDetail,
                                inputs = calculatorDetail.fields.associate { it.name to "" },
                                selectedUnits = defaultUnits,
                                baseUnits = baseUnits,
                                isLoading = false,
                                result = null,
                            )
                        }
                    }

                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                errorMessage = (result.error as? DataError.Network)?.toNetworkErrorMessageId()
                                    .toString(),
                                isLoading = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun updateSelectedUnit(fieldName: String, unit: String) {
        _uiState.update { state ->
            state.copy(selectedUnits = state.selectedUnits.toMutableMap().apply { put(fieldName, unit) })
        }
    }

    fun updateInput(fieldName: String, value: String) {
        _uiState.update { state ->
            state.copy(inputs = state.inputs.toMutableMap().apply { put(fieldName, value) })
        }
    }

    fun calculateResult() {
        val state = _uiState.value
        val formula = state.calculatorDetail?.formula ?: return
        val inputs = state.inputs
        val selectedUnits = state.selectedUnits
        val baseUnits = state.baseUnits
        val resultUnit = state.calculatorDetail?.resultUnit ?: "Unknown Unit"

        Timber.d("Formula: $formula")
        Timber.d("Inputs: $inputs")
        Timber.d("Selected Units: $selectedUnits")
        Timber.d("Base Units: $baseUnits")
        Timber.d( "Result Unit: $resultUnit")

        if (inputs.values.any { it.isBlank() }) {
            Timber.e("Some inputs are blank!")
            return
        }

        try {
            val convertedInputs = inputs.mapNotNull { (key, value) ->
                val numericValue = value.toDoubleOrNull()
                if (numericValue == null) {
                    Timber.e("Invalid number format for key: $key, value: $value")
                    return@mapNotNull null
                }

                val unit = selectedUnits[key]
                if (unit == null) {
                    Timber.e("No unit selected for key: $key")
                    return@mapNotNull null
                }

                val baseUnit = baseUnits[key]
                if (baseUnit == null) {
                    Timber.e("No base unit defined for key: $key")
                    return@mapNotNull null
                }

                val convertedValue = convertToBaseUnit(numericValue, unit, baseUnit)
                Timber.d("Converted: $key -> $convertedValue $baseUnit (from $numericValue $unit)")

                Argument(key.lowercase(), convertedValue)
            }.toTypedArray()

            Timber.d("Converted Inputs: ${convertedInputs.joinToString { "${it.argumentName} = ${it.argumentValue}" }}")

            val expression = Expression(formula, *convertedInputs)
            val result = expression.calculate()

            Timber.d("Expression result: $result")

            val finalResult = if (result.isNaN()) {
                Timber.e( "Calculation returned NaN!")
                "Error in calculation"
            } else {
                "%.2f $resultUnit".format(result)
            }

            val interpretation = getInterpretation(result)
            Timber.d("Interpretation: $interpretation")

            _uiState.update { it.copy(result = finalResult, interpretation = interpretation) }
        } catch (e: Exception) {
            Timber.e("Exception in calculation: ${e.message}", e)
            _uiState.update { it.copy(result = "Error in calculation", interpretation = null) }
        }
    }

    private fun getInterpretation(result: Double): Interpretation? {
        val interpretations = _uiState.value.calculatorDetail?.interpretations ?: return null

        return interpretations.find { result in it.min..it.max }?.let {
            Interpretation(it.min, it.max, it.label, it.color)
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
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
            if (_uiState.value.isBookmarked) {
                bookmarkRepository.removeBookmark(calculator.id)
            } else {
                bookmarkRepository.addBookmark(calculator)
            }
            observeBookmarkStatus(calculator.id) // Refresh bookmark status
        }
    }
}
