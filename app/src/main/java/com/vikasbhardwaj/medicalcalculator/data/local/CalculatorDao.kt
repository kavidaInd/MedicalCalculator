package com.vikasbhardwaj.medicalcalculator.data.local

import androidx.room.*
import com.vikasbhardwaj.medicalcalculator.data.local.entity.*

@Dao
interface CalculatorDao {
    // Insert & Update
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CalculatorCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculators(calculators: List<CalculatorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculatorDetail(calculatorDetail: CalculatorDetailEntity)

    // Get Data
    @Query("SELECT * FROM calculator_categories")
    suspend fun getCategories(): List<CalculatorCategoryEntity>

    @Query("SELECT * FROM calculators WHERE categoryId = :categoryId")
    suspend fun getCalculators(categoryId: String): List<CalculatorEntity>

    @Query("SELECT * FROM calculator_details WHERE id = :calculatorId")
    suspend fun getCalculatorDetail(calculatorId: String): CalculatorDetailEntity?

    // Delete
    @Query("DELETE FROM calculator_categories")
    suspend fun clearCategories()

    @Query("DELETE FROM calculators")
    suspend fun clearCalculators()

    @Query("DELETE FROM calculator_details")
    suspend fun clearCalculatorDetails()
}
