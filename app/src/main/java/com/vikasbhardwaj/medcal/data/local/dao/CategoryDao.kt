package com.vikasbhardwaj.medcal.data.local.dao

import androidx.room.*
import com.vikasbhardwaj.medcal.data.local.entity.CategoryEntity

@Dao
interface CategoryDao {
    // Insert & Update
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    // Get Data
    @Query("SELECT * FROM categories")
    suspend fun getCategories(): List<CategoryEntity>

    // Delete
    @Query("DELETE FROM categories")
    suspend fun clearCategories()
}
