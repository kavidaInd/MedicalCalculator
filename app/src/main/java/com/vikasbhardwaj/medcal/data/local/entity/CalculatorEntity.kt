package com.vikasbhardwaj.medcal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculators")
public data class CalculatorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val categoryId: String
)
