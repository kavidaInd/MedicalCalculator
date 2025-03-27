package com.vikasbhardwaj.medicalcalculator.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorDetailEntity

@Dao
interface CalculatorDetailsDao {
    // Insert & Update
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculatorDetail(calculatorDetail: CalculatorDetailEntity)

    // Get Data
    @Query("SELECT * FROM calculator_details WHERE id = :calculatorId")
    suspend fun getCalculatorDetail(calculatorId: String): CalculatorDetailEntity?

    // Delete
    @Query("DELETE FROM calculator_details")
    suspend fun clearCalculatorDetails()
}
