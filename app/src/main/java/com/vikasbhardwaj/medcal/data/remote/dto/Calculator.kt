package com.vikasbhardwaj.medcal.data.remote.dto

public data class Calculator(
    val id: String,
    val name: String,
    val description: String,
    val categoryId: String? = null,
    val categoryIcon: String? = null,
    val isPro: Boolean? = false
)
