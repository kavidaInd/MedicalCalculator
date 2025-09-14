package com.vikasbhardwaj.medcal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "last_update_tracker")
public data class LastUpdateEntity(
    @PrimaryKey val id: String, // Unique identifier (e.g., categoryId, "category_list", calculatorId)
    val categoryId: String?, // Only needed for calculators (null for categories)
    val type: String, // "category", "calculator_list", "calculator"
    val lastUpdated: Long // Timestamp in milliseconds
)
