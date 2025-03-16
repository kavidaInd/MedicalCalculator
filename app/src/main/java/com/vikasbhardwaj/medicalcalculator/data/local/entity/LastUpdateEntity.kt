package com.vikasbhardwaj.medicalcalculator.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "last_update_tracker")
data class LastUpdateEntity(
    @PrimaryKey val id: String, // Can be category ID, calculator list ID, or calculator ID
    val type: String, // "category", "calculator_list", "calculator"
    val lastUpdated: Long // Timestamp in milliseconds
)