package com.vikasbhardwaj.medicalcalculator.data.remote.dto

data class Calculator(
    val id: String,
    val name: String,
    val description: String,
    val categoryId: String? = null,
    val categoryIcon: String? = null,
    val isPro: Boolean? = false
)
