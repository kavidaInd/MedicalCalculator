package com.vikasbhardwaj.medcal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
public data class BookmarkEntity(
    @PrimaryKey val calculatorId: String,
    val calculatorName: String,
    val categoryId: String // 🔹 Change this from categoryName to categoryId
) {
    public fun toCalculator(): CalculatorEntity {
        return CalculatorEntity(
            id = calculatorId,
            name = calculatorName,
            description = "", // Placeholder (fetch if needed)
            categoryId = categoryId // 🔹 Now correctly mapped
        )
    }
}
