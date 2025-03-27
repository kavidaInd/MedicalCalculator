package com.vikasbhardwaj.medicalcalculator.data.repository

import com.vikasbhardwaj.medicalcalculator.data.local.dao.BookmarkDao
import com.vikasbhardwaj.medicalcalculator.data.local.entity.BookmarkEntity
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BookmarkRepository @Inject constructor(private val bookmarkDao: BookmarkDao) {

    fun isBookmarkedFlow(calculatorId: String): Flow<Boolean> {
        return bookmarkDao.getBookmarkByIdFlow(calculatorId).map { it != null } // ✅ Implemented
    }

    fun getBookmarks(): Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()

    suspend fun toggleBookmark(calculator: CalculatorDetail, isBookmarked: Boolean) {
        if (isBookmarked) {
            bookmarkDao.deleteBookmark(calculator.id) // ✅ Delete if already bookmarked
        } else {
            bookmarkDao.insertBookmark(
                BookmarkEntity(calculator.id, calculator.title, calculator.title)
            )
        }
    }

    suspend fun isBookmarked(calculatorId: String): Boolean {
        return bookmarkDao.getBookmark(calculatorId) != null // ✅ Fix: Return Boolean directly
    }

    suspend fun addBookmark(calculator: CalculatorDetail) {
        bookmarkDao.insertBookmark(
            BookmarkEntity(calculator.id, calculator.title, calculator.title)
        )
    }

    suspend fun removeBookmark(calculatorId: String) {
        bookmarkDao.deleteBookmark(calculatorId) // ✅ Remove bookmark
    }
}
