package com.vikasbhardwaj.medicalcalculator.presentation.categories

import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorCategory

data class CategoriesUiState(
    val isLoading: Boolean = false,
    val categories: List<CalculatorCategory> = emptyList(), // Expecting List<Category>
    val errorMessage: Int? = null
)
