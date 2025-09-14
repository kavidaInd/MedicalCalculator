package com.vikasbhardwaj.medcal.data.remote.dto

import com.vikasbhardwaj.medcal.presentation.util.sanitize

public data class CalculatorDetail(
    val id: String,
    val title: String,
    val description: String,
    val formula: String,
    val resultUnit: String,
    val fields: List<Field>,
    val interpretations: List<Interpretation>? = null
)

public data class VisibleIf(
    val fieldName: String,      // which field to watch
    val valueEquals: String? = null, // exact match trigger
    val valueIn: List<String>? = null, // allow multiple match options
    val valueNot: String? = null, // hidden if matches this
    val minValue: Float? = null,
    val maxValue: Float? = null
)

public data class Field(
    val name: String,
    val unit: List<String>? = null,
    val baseUnit: String?=null,
    val type: String,
    val options: List<String>? = null,
    val optionsValue: Map<String, Double>? = null,
    val conversionFactor: Map<String, Double>? = null,

    val min: Float? = null,
    val max: Float? = null,
    val step: Float? = null,
    val default: String? = null,
    val hint: String? = null,

    val visibleIf: VisibleIf? = null
) {
    public fun isVisibleBasedOn(inputs: Map<String, Any?>): Boolean {
        val condition = this.visibleIf ?: return true // visibleIf not defined = always visible

        val targetFieldName = sanitize(condition.fieldName ?: return true)
        val targetValue = inputs[targetFieldName]?.toString()?.trim() ?: return false

        // Handle visibility conditions
        condition.valueEquals?.let {
            return targetValue == it
        }

        condition.valueIn?.let {
            return it.contains(targetValue)
        }

        condition.valueNot?.let {
            return !it.contains(targetValue)
        }

        val numberValue = targetValue.toFloatOrNull() ?: return false

        condition.minValue?.let {
            if (numberValue < it) return false
        }

        condition.maxValue?.let {
            if (numberValue > it) return false
        }

        return true
    }

}
