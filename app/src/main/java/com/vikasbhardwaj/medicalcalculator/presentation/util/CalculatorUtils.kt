package com.vikasbhardwaj.medicalcalculator.presentation.util

import timber.log.Timber

fun convertToBaseUnit(value: Double, fromUnit: String, toUnit: String, conversionFactor: Map<String, Double>? = null): Double {
    if (fromUnit == toUnit) return value

    // Normalize unit names (ensure matching case)
    val normalizedFromUnit = fromUnit.lowercase()
    val normalizedToUnit = toUnit.lowercase()

    // 1️⃣ Check if field-specific conversionFactor is available
    conversionFactor?.let {
        val fromFactor = it[normalizedFromUnit]
        val toFactor = it[normalizedToUnit]

        if (fromFactor != null && toFactor != null) {
            val convertedValue = (value / fromFactor) * toFactor
            Timber.d("Converted $value $fromUnit -> $convertedValue $toUnit (using field conversion factor)")
            return convertedValue
        }
    }

    // 2️⃣ Fallback to predefined conversion map
    val conversionMap = mapOf(
        // Length conversions
        "m" to mapOf("cm" to 100.0, "mm" to 1000.0, "in" to 39.3701, "ft" to 3.28084, "yd" to 1.09361, "mile" to 0.000621371),
        "cm" to mapOf("m" to 0.01, "mm" to 10.0, "in" to 0.393701, "ft" to 0.0328084, "yd" to 0.0109361, "mile" to 0.00000621371),
        "mm" to mapOf("m" to 0.001, "cm" to 0.1, "in" to 0.0393701, "ft" to 0.00328084, "yd" to 0.00109361, "mile" to 0.000000621371),
        "in" to mapOf("m" to 0.0254, "cm" to 2.54, "mm" to 25.4, "ft" to 0.0833333, "yd" to 0.0277778, "mile" to 0.0000157828),

        // Mass conversions
        "kg" to mapOf("g" to 1000.0, "mg" to 1_000_000.0, "lb" to 2.20462, "oz" to 35.274),
        "g" to mapOf("kg" to 0.001, "mg" to 1000.0, "lb" to 0.00220462, "oz" to 0.035274),

        // Blood glucose conversion
        "mg/dl" to mapOf("mmol/l" to 0.0555),
        "mmol/l" to mapOf("mg/dl" to 18.0182),

        // Temperature conversions
        "c" to mapOf("f" to { v: Double -> v * 9 / 5 + 32 }, "k" to { v: Double -> v + 273.15 }),
        "f" to mapOf("c" to { v: Double -> (v - 32) * 5 / 9 }, "k" to { v: Double -> (v - 32) * 5 / 9 + 273.15 }),
        "k" to mapOf("c" to { v: Double -> v - 273.15 }, "f" to { v: Double -> (v - 273.15) * 9 / 5 + 32 })
    )

    return when (val conversion = conversionMap[normalizedFromUnit]?.get(normalizedToUnit)) {
        is Double -> {
            Timber.d("Converted $value $fromUnit -> ${value * conversion} $toUnit (using predefined map)")
            value * conversion
        }
        is Function1<*, *> -> {
            val result = (conversion as (Double) -> Double)(value)
            Timber.d("Converted $value $fromUnit -> $result $toUnit (using predefined map)")
            result
        }
        else -> {
            Timber.e("Unknown conversion: $fromUnit -> $toUnit. Returning original value.")
            value
        }
    }
}
