package com.vikasbhardwaj.medicalcalculator.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculator_categories")
data class CalculatorCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val slug: String
)
