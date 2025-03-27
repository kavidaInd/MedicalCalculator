package com.vikasbhardwaj.medicalcalculator.data.local.dao

import androidx.room.*
import com.vikasbhardwaj.medicalcalculator.data.local.entity.*

@Dao
interface CalculatorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculators(calculators: List<CalculatorEntity>)

    @Query("SELECT * FROM calculators WHERE categoryId = :categoryId")
    suspend fun getCalculators(categoryId: String): List<CalculatorEntity>

    @Query("DELETE FROM calculators")
    suspend fun clearCalculators()

    @Query("SELECT * FROM calculators WHERE name LIKE '%' || :query || '%'")
    suspend fun searchCalculators(query: String): List<CalculatorEntity>

    @Query("SELECT * FROM calculators")
    suspend fun getAllCalculators(): List<CalculatorEntity>
}
