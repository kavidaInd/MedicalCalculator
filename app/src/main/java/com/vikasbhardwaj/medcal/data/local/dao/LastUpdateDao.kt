package com.vikasbhardwaj.medcal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikasbhardwaj.medcal.data.local.entity.LastUpdateEntity

@Dao
public interface LastUpdateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public suspend fun insertOrUpdate(lastUpdate: LastUpdateEntity)

    @Query("SELECT lastUpdated FROM last_update_tracker WHERE id = :id")
    public suspend fun getLastUpdate(id: String): Long?

    @Query("DELETE FROM last_update_tracker WHERE lastUpdated < :threshold")
    public suspend fun clearExpiredData(threshold: Long)

    @Query("SELECT lastUpdated FROM last_update_tracker WHERE id = :id LIMIT 1")
    public suspend fun getLastUpdatedTime(id: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public suspend fun updateLastUpdatedTime(lastUpdateEntity: LastUpdateEntity)
}
