package com.vikasbhardwaj.medicalcalculator.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikasbhardwaj.medicalcalculator.data.local.entity.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

    @Query("SELECT * FROM bookmarks WHERE calculatorId = :id")
    suspend fun getBookmark(id: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE calculatorId = :id")
    suspend fun deleteBookmark(id: String)

    @Query("SELECT * FROM bookmarks")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT COUNT(*) > 0 FROM bookmarks WHERE calculatorId = :id")
    fun isBookmarked(id: String): Flow<Boolean>  // ✅ Returns Flow<Boolean> directly

    @Query("SELECT * FROM bookmarks WHERE calculatorId = :calculatorId LIMIT 1")
    fun getBookmarkByIdFlow(calculatorId: String): Flow<BookmarkEntity?>
}