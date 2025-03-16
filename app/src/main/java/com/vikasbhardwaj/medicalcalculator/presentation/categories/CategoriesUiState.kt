package com.vikasbhardwaj.medicalcalculator.presentation.categories

import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category

data class CategoriesUiState(
    val isLoading: Boolean = false,
    val categories: List<Category> = emptyList(), // Expecting List<Category>
    val errorMessage: Int? = null
)
