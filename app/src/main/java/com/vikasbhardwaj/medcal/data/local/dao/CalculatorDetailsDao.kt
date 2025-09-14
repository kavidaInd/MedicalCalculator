package com.vikasbhardwaj.medcal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikasbhardwaj.medcal.data.local.entity.CalculatorDetailEntity

@Dao
public interface CalculatorDetailsDao {
    // Insert & Update
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public suspend fun insertCalculatorDetail(calculatorDetail: CalculatorDetailEntity)

    // Get Data
    @Query("SELECT * FROM calculator_details WHERE id = :calculatorId")
    public suspend fun getCalculatorDetail(calculatorId: String): CalculatorDetailEntity?

    // Delete
    @Query("DELETE FROM calculator_details")
    public suspend fun clearCalculatorDetails()
}
