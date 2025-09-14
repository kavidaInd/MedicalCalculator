package com.vikasbhardwaj.medcal.data.remote.dto

/**
 * 📌 **Interpretation Model**
 */
public data class Interpretation(
    val min: Double,
    val max: Double,
    val label: String,
    val color: String
) {
    public companion object {
        public fun getInterpretation(value: Double, interpretations: List<Interpretation>): Interpretation? {
            return interpretations.find { value in it.min..it.max }
        }
    }
}
