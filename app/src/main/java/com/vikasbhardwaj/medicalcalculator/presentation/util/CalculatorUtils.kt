package com.vikasbhardwaj.medicalcalculator.presentation.util

import timber.log.Timber

public fun convertToBaseUnit(value: Double, fromUnit: String, toUnit: String): Double {
    if (fromUnit == toUnit) return value

    // Normalize unit names (ensure matching case)
    val normalizedFromUnit = fromUnit.lowercase()
    val normalizedToUnit = toUnit.lowercase()


    val conversionMap = mapOf(
        // Length conversions
        "m" to mapOf("cm" to 100.0, "mm" to 1000.0, "in" to 39.3701, "ft" to 3.28084, "yd" to 1.09361, "mile" to 0.000621371),
        "cm" to mapOf("m" to 0.01, "mm" to 10.0, "in" to 0.393701, "ft" to 0.0328084, "yd" to 0.0109361, "mile" to 0.00000621371),
        "mm" to mapOf("m" to 0.001, "cm" to 0.1, "in" to 0.0393701, "ft" to 0.00328084, "yd" to 0.00109361, "mile" to 0.000000621371),
        "in" to mapOf("m" to 0.0254, "cm" to 2.54, "mm" to 25.4, "ft" to 0.0833333, "yd" to 0.0277778, "mile" to 0.0000157828),
        "ft" to mapOf("m" to 0.3048, "cm" to 30.48, "mm" to 304.8, "in" to 12.0, "yd" to 0.333333, "mile" to 0.000189394),
        "yd" to mapOf("m" to 0.9144, "cm" to 91.44, "mm" to 914.4, "in" to 36.0, "ft" to 3.0, "mile" to 0.000568182),
        "mile" to mapOf("m" to 1609.34, "cm" to 160934.0, "mm" to 1.609e+6, "in" to 63360.0, "ft" to 5280.0, "yd" to 1760.0),

        // Mass conversions
        "kg" to mapOf("g" to 1000.0, "mg" to 1_000_000.0, "lb" to 2.20462, "oz" to 35.274),
        "g" to mapOf("kg" to 0.001, "mg" to 1000.0, "lb" to 0.00220462, "oz" to 0.035274),
        "mg" to mapOf("kg" to 0.000001, "g" to 0.001, "lb" to 0.00000220462, "oz" to 0.000035274),
        "lb" to mapOf("kg" to 0.453592, "g" to 453.592, "mg" to 453592.0, "oz" to 16.0),
        "oz" to mapOf("kg" to 0.0283495, "g" to 28.3495, "mg" to 28349.5, "lb" to 0.0625),

        // Temperature conversions
        "C" to mapOf("F" to { v: Double -> v * 9 / 5 + 32 }, "K" to { v: Double -> v + 273.15 }),
        "F" to mapOf("C" to { v: Double -> (v - 32) * 5 / 9 }, "K" to { v: Double -> (v - 32) * 5 / 9 + 273.15 }),
        "K" to mapOf("C" to { v: Double -> v - 273.15 }, "F" to { v: Double -> (v - 273.15) * 9 / 5 + 32 }),

        // Area conversions
        "m²" to mapOf("cm²" to 10_000.0, "mm²" to 1_000_000.0, "inch²" to 1550.0, "ft²" to 10.764, "yard²" to 1.196, "acre" to 0.000247105, "hectare" to 0.0001),
        "cm²" to mapOf("m²" to 0.0001, "mm²" to 100.0, "inch²" to 0.155, "ft²" to 0.0010764, "yard²" to 0.0001196, "acre" to 0.0000000247105, "hectare" to 0.00000001),

        // Volume conversions
        "m³" to mapOf("cm³" to 1_000_000.0, "liter" to 1000.0, "ml" to 1_000_000.0, "gallon" to 264.172, "quart" to 1056.69, "pint" to 2113.38, "cup" to 4226.75),
        "liter" to mapOf("m³" to 0.001, "cm³" to 1000.0, "ml" to 1000.0, "gallon" to 0.264172, "quart" to 1.05669, "pint" to 2.11338, "cup" to 4.22675),

        // Time conversions
        "s" to mapOf("ms" to 1000.0, "min" to 1 / 60.0, "h" to 1 / 3600.0, "day" to 1 / 86400.0),
        "min" to mapOf("s" to 60.0, "h" to 1 / 60.0, "day" to 1 / 1440.0),
        "h" to mapOf("s" to 3600.0, "min" to 60.0, "day" to 1 / 24.0),
        "day" to mapOf("s" to 86400.0, "min" to 1440.0, "h" to 24.0)
    )

    return when (val conversion = conversionMap[normalizedFromUnit]?.get(normalizedToUnit)) {
        is Double -> {
            Timber.d("Converted $value $fromUnit -> ${value * conversion} $toUnit")
            value * conversion
        }
        is Function1<*, *> -> {
            val result = (conversion as (Double) -> Double)(value)
            Timber.d("Converted $value $fromUnit -> $result $toUnit")
            result
        }
        else -> {
            Timber.e("Unknown conversion: $fromUnit -> $toUnit. Returning original value.")
            value
        }
    }
}
