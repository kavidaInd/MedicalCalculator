package com.vikasbhardwaj.medicalcalculator.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val calculatorId: String,
    val calculatorName: String,
    val categoryName: String
)