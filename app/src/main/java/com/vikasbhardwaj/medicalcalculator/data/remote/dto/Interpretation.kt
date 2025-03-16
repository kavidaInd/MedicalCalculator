package com.vikasbhardwaj.medicalcalculator.data.remote.dto

/**
 * 📌 **Interpretation Model**
 */
data class Interpretation(
    val min: Double,
    val max: Double,
    val label: String,
    val color: String
) {
    companion object {
        fun getInterpretation(value: Double, interpretations: List<Interpretation>): Interpretation? {
            return interpretations.find { value in it.min..it.max }
        }
    }
}
