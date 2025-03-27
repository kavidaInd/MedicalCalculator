package com.vikasbhardwaj.medicalcalculator.presentation.categories

import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator

data class CategoriesUiState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(),
    val searchedCalculators: List<Calculator> = emptyList(), // ✅ List of searched calculators
    val errorMessage: Int? = null
)
