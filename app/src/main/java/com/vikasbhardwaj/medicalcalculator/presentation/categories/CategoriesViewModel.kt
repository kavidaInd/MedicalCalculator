package com.vikasbhardwaj.medicalcalculator.presentation.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.repository.MedicalCalculatorRepositoryImpl
import com.vikasbhardwaj.medicalcalculator.domain.util.DataError
import com.vikasbhardwaj.medicalcalculator.domain.util.Result
import com.vikasbhardwaj.medicalcalculator.presentation.util.toNetworkErrorMessageId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val repository: MedicalCalculatorRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        refreshCalculatorsIfNeeded()
        getCategories()
    }

    private fun getCategories() {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            repository.getCategories().collect { result ->
                when (result) {
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                errorMessage = (result.error as? DataError.Network)?.toNetworkErrorMessageId(),
                                isLoading = false
                            )
                        }
                    }

                    is Result.Success -> {
                        _uiState.update {
                            it.copy(
                                categories = result.data,
                                isLoading = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun searchCalculators(query: String) {
        if (query.isBlank()) {
            _uiState.update { it.copy(searchedCalculators = emptyList(), isLoading = false) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            repository.searchCalculators(query).collect { result ->
                when (result) {
                    is Result.Error -> {
                        _uiState.update {
                            it.copy(
                                errorMessage = (result.error as? DataError.Network)?.toNetworkErrorMessageId(),
                                isLoading = false
                            )
                        }
                    }

                    is Result.Success -> {
                        _uiState.update {
                            it.copy(
                                searchedCalculators = result.data,
                                isLoading = false
                            )
                        }
                    }
                }
            }
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchedCalculators = emptyList()) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * ✅ Check if calculators are outdated and update them if needed
     */
    private fun refreshCalculatorsIfNeeded() {
        viewModelScope.launch {
            val isExpired = repository.isCalculatorsDataExpired() // Check expiry from DB
            if (isExpired) {
                repository.updateAllCalculators() // Fetch and update calculators
            }
        }
    }

}