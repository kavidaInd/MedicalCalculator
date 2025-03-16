package com.vikasbhardwaj.medicalcalculator.data.local

import androidx.room.*
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorCategoryEntity

@Dao
interface CategoryDao {
    // Insert & Update
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CalculatorCategoryEntity>)

    // Get Data
    @Query("SELECT * FROM calculator_categories")
    suspend fun getCategories(): List<CalculatorCategoryEntity>

    // Delete
    @Query("DELETE FROM calculator_categories")
    suspend fun clearCategories()
}
