package com.vikasbhardwaj.medcal.data.local.dao

import androidx.room.*
import com.vikasbhardwaj.medcal.data.local.entity.*

@Dao
public interface CalculatorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public suspend fun insertCalculators(calculators: List<CalculatorEntity>)

    @Query("SELECT * FROM calculators WHERE categoryId = :categoryId")
    public suspend fun getCalculators(categoryId: String): List<CalculatorEntity>

    @Query("DELETE FROM calculators")
    public suspend fun clearCalculators()

    @Query("SELECT * FROM calculators WHERE name LIKE '%' || :query || '%'")
    public suspend fun searchCalculators(query: String): List<CalculatorEntity>

    @Query("SELECT * FROM calculators")
    public suspend fun getAllCalculators(): List<CalculatorEntity>
}
