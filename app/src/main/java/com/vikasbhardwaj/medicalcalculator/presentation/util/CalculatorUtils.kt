package com.vikasbhardwaj.medicalcalculator.presentation.util

import timber.log.Timber

fun sanitize(name: String): String {
    return name.trim().replace(Regex("[^A-Za-z0-9_]"), "_").lowercase()
}

fun convertToBaseUnit(
    value: Double,
    fromUnit: String,
    toUnit: String,
    conversionFactor: Map<String, Double>? = null
): Double {
    if (fromUnit == toUnit) return value

    val normalizedFromUnit = fromUnit.lowercase()
    val normalizedToUnit = toUnit.lowercase()

    // 1️⃣ Field-specific conversion factors
    conversionFactor?.let {
        val fromFactor = it[normalizedFromUnit]
        val toFactor = it[normalizedToUnit]

        if (fromFactor != null && toFactor != null) {
            val convertedValue = (value / fromFactor) * toFactor
            Timber.d("Converted $value $fromUnit -> $convertedValue $toUnit (using field conversion factor)")
            return convertedValue
        } else {
            Timber.w("Missing field-specific factor for $normalizedFromUnit or $normalizedToUnit")
        }
    }

    // 2️⃣ Predefined conversion map
    val predefinedConversionMap = generateBidirectionalConversionMap(numericConversionMap())
    val temperatureConversionMap = temperatureConversionMap()

    // First check numeric conversions
    predefinedConversionMap[normalizedFromUnit]?.get(normalizedToUnit)?.let { conversionFactor ->
        val result = value * conversionFactor
        Timber.d("Converted $value $fromUnit -> $result $toUnit (using numeric conversion map)")
        return result
    }

    // Then check temperature conversions
    temperatureConversionMap[normalizedFromUnit]?.get(normalizedToUnit)?.let { conversionFunction ->
        val result = conversionFunction(value)
        Timber.d("Converted $value $fromUnit -> $result $toUnit (using temperature conversion map)")
        return result
    }

    // No conversion found
    Timber.e("No conversion found from '$fromUnit' to '$toUnit'. Returning original value.")
    return value
}

/**
 * Generates a bidirectional map for numeric conversions.
 */
private fun generateBidirectionalConversionMap(
    map: Map<String, Map<String, Double>>
): Map<String, Map<String, Double>> {
    val bidirectionalMap = mutableMapOf<String, MutableMap<String, Double>>()

    for ((fromUnit, targets) in map) {
        bidirectionalMap.computeIfAbsent(fromUnit) { mutableMapOf() }
        for ((toUnit, conversion) in targets) {
            bidirectionalMap[fromUnit]!![toUnit] = conversion

            // Add reverse conversion for numeric factors
            bidirectionalMap.computeIfAbsent(toUnit) { mutableMapOf() }
            bidirectionalMap[toUnit]!![fromUnit] = 1 / conversion
        }
    }

    return bidirectionalMap
}

/**
 * Numeric conversion map for length and mass.
 */
private fun numericConversionMap(): Map<String, Map<String, Double>> {
    return mapOf(
        // Length
        "m" to mapOf("cm" to 100.0, "mm" to 1000.0, "in" to 39.3701, "ft" to 3.28084),
        "cm" to mapOf("m" to 0.01, "mm" to 10.0, "in" to 0.393701, "ft" to 0.0328084),
        "mm" to mapOf("m" to 0.001, "cm" to 0.1, "in" to 0.0393701, "ft" to 0.00328084),
        "in" to mapOf("m" to 0.0254, "cm" to 2.54, "mm" to 25.4, "ft" to 0.0833333),

        // Mass
        "kg" to mapOf("g" to 1000.0, "mg" to 1_000_000.0, "lb" to 2.20462, "oz" to 35.274),
        "g" to mapOf("kg" to 0.001, "mg" to 1000.0, "lb" to 0.00220462, "oz" to 0.035274)
    )
}

/**
 * Temperature conversion map.
 */
private fun temperatureConversionMap(): Map<String, Map<String, (Double) -> Double>> {
    return mapOf(
        "c" to mapOf(
            "f" to { v: Double -> v * 9 / 5 + 32 },
            "k" to { v: Double -> v + 273.15 }
        ),
        "f" to mapOf(
            "c" to { v: Double -> (v - 32) * 5 / 9 },
            "k" to { v: Double -> (v - 32) * 5 / 9 + 273.15 }
        ),
        "k" to mapOf(
            "c" to { v: Double -> v - 273.15 },
            "f" to { v: Double -> (v - 273.15) * 9 / 5 + 32 }
        )
    )
}