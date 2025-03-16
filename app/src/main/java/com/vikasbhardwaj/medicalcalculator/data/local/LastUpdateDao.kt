package com.vikasbhardwaj.medicalcalculator.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikasbhardwaj.medicalcalculator.data.local.entity.LastUpdateEntity

@Dao
interface LastUpdateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(lastUpdate: LastUpdateEntity)

    @Query("SELECT lastUpdated FROM last_update_tracker WHERE id = :id AND type = :type")
    suspend fun getLastUpdate(id: String, type: String): Long?

    @Query("DELETE FROM last_update_tracker WHERE lastUpdated < :threshold")
    suspend fun clearExpiredData(threshold: Long)
}