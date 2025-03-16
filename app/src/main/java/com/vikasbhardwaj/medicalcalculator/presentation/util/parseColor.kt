package com.vikasbhardwaj.medicalcalculator.presentation.util

import androidx.compose.ui.graphics.Color

fun parseColor(colorString: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(colorString))
    } catch (e: Exception) {
        Color.Black // Default color if parsing fails
    }
}
