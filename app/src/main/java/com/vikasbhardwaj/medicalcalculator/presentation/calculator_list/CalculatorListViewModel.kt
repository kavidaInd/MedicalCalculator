package com.vikasbhardwaj.medicalcalculator.presentation.calculator_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.repository.MedicalCalculatorRepositoryImpl
import dagger.hilt.android.lifecycle.HiltViewModel
import com.vikasbhardwaj.medicalcalculator.domain.util.DataError
import com.vikasbhardwaj.medicalcalculator.domain.util.Result
import com.vikasbhardwaj.medicalcalculator.presentation.util.toNetworkErrorMessageId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalculatorListViewModel @Inject constructor(
    private val repository: MedicalCalculatorRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorListUiState())
    val uiState = _uiState.asStateFlow()

    fun fetchCalculators(category: String) {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            repository.getCalculators(category).collect { result ->
                when (result) {
                    is Result.Success -> {
                        _uiState.update { it.copy(calculators = result.data, isLoading = false) }
                    }
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                errorMessage = (result.error as? DataError.Network)?.toNetworkErrorMessageId(),
                                isLoading = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

data class CalculatorListUiState(
    val calculators: List<Calculator> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: Int? = null
)
