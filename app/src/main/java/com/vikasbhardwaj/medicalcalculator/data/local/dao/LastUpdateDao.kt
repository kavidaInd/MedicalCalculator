package com.vikasbhardwaj.medicalcalculator.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikasbhardwaj.medicalcalculator.data.local.entity.LastUpdateEntity

@Dao
interface LastUpdateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(lastUpdate: LastUpdateEntity)

    @Query("SELECT lastUpdated FROM last_update_tracker WHERE id = :id")
    suspend fun getLastUpdate(id: String): Long?

    @Query("DELETE FROM last_update_tracker WHERE lastUpdated < :threshold")
    suspend fun clearExpiredData(threshold: Long)

    @Query("SELECT lastUpdated FROM last_update_tracker WHERE id = :id LIMIT 1")
    suspend fun getLastUpdatedTime(id: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateLastUpdatedTime(lastUpdateEntity: LastUpdateEntity)
}
