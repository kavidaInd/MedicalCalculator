package com.vikasbhardwaj.medcal.data.local.dao

import androidx.room.*
import com.vikasbhardwaj.medcal.data.local.entity.CategoryEntity

@Dao
public interface CategoryDao {
    // Insert & Update
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public suspend fun insertCategories(categories: List<CategoryEntity>)

    // Get Data
    @Query("SELECT * FROM categories")
    public suspend fun getCategories(): List<CategoryEntity>

    // Delete
    @Query("DELETE FROM categories")
    public suspend fun clearCategories()
}
