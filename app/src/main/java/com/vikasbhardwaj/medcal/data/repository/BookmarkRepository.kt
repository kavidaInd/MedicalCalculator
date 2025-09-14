package com.vikasbhardwaj.medcal.data.repository

import com.vikasbhardwaj.medcal.data.local.dao.BookmarkDao
import com.vikasbhardwaj.medcal.data.local.entity.BookmarkEntity
import com.vikasbhardwaj.medcal.data.remote.dto.CalculatorDetail
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BookmarkRepository @Inject constructor(private val bookmarkDao: BookmarkDao) {

    fun isBookmarkedFlow(calculatorId: String): Flow<Boolean> {
        return bookmarkDao.isBookmarked(calculatorId)
    }

    fun getBookmarks(): Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()

    suspend fun toggleBookmark(calculator: CalculatorDetail, isBookmarked: Boolean) {
        if (isBookmarked) {
            bookmarkDao.deleteBookmark(calculator.id)
        } else {
            bookmarkDao.insertBookmark(
                BookmarkEntity(calculator.id, calculator.title, calculator.title)
            )
        }
    }

    suspend fun isBookmarked(calculatorId: String): Boolean {
        return bookmarkDao.getBookmark(calculatorId) != null
    }

    suspend fun addBookmark(calculator: CalculatorDetail) {
        bookmarkDao.insertBookmark(
            BookmarkEntity(calculator.id, calculator.title, calculator.title)
        )
    }

    suspend fun removeBookmark(calculatorId: String) {
        bookmarkDao.deleteBookmark(calculatorId)
    }
}
