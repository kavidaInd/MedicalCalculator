package com.vikasbhardwaj.medicalcalculator.data.remote.dto

data class CalculatorDetail(
    val id: String,
    val title: String,
    val description: String,
    val formula: String,
    val resultUnit: String,
    val fields: List<Field>,
    val interpretations: List<Interpretation>? = null
)

data class Field(
    val name: String,
    val unit: List<String>,
    val baseUnit: String,
    val type: String,
    val options: List<String>? = null,
    val optionsValue: Map<String, Double>? = null,
    val conversionFactor: Map<String, Double>? = null
)