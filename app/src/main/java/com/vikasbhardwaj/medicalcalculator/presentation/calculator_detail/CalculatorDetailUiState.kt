package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Interpretation

data class CalculatorDetailUiState(
    val isLoading: Boolean = false,
    val calculatorDetail: CalculatorDetail? = null,
    val inputs: Map<String, String> = emptyMap(),
    val selectedUnits: Map<String, String> = emptyMap(),
    val baseUnits: Map<String, String> = emptyMap(), // Store base units
    val result: String? = null,  // Separate field for result
    val interpretation: Interpretation? = null, // ✅ Interpretation for the result
    val errorMessage: String? = null,
    val information: String? = null, // 🔹 New field for Markdown content
    val isBookmarked: Boolean = false // ✅ Add this property
)
