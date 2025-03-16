package com.vikasbhardwaj.medicalcalculator.data.repository

import com.vikasbhardwaj.medicalcalculator.data.local.BookmarkDao
import com.vikasbhardwaj.medicalcalculator.data.local.entity.BookmarkEntity
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject

class BookmarkRepository @Inject constructor(private val bookmarkDao: BookmarkDao) {

    fun getBookmarks(): Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()

    suspend fun toggleBookmark(calculator: CalculatorDetail, isBookmarked: Boolean) {
        if (isBookmarked) {
            bookmarkDao.deleteBookmark(calculator.id)
        } else {
            bookmarkDao.insertBookmark(BookmarkEntity(calculator.id, calculator.title, calculator.title))
        }
    }

    suspend fun isBookmarked(calculatorId: String): Boolean {
        return bookmarkDao.getBookmark(calculatorId) != null
    }

    fun isBookmarkedFlow(calculatorId: String): Flow<Boolean> {
        return bookmarkDao.isBookmarked(calculatorId) // ✅ Uses the new DAO method
    }

    suspend fun addBookmark(calculator: CalculatorDetail) {
        bookmarkDao.insertBookmark(BookmarkEntity(calculator.id, calculator.title, calculator.title))
    }

    suspend fun removeBookmark(calculatorId: String) {
        bookmarkDao.deleteBookmark(calculatorId)
    }

    fun getAllBookmarks(): Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
}
