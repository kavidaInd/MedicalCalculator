package com.vikasbhardwaj.medcal.data.repository

import com.vikasbhardwaj.medcal.data.local.dao.BookmarkDao
import com.vikasbhardwaj.medcal.data.local.entity.BookmarkEntity
import com.vikasbhardwaj.medcal.data.remote.dto.CalculatorDetail
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

public class BookmarkRepository @Inject constructor(private val bookmarkDao: BookmarkDao) {

    public fun isBookmarkedFlow(calculatorId: String): Flow<Boolean> {
        return bookmarkDao.isBookmarked(calculatorId)
    }

    public fun getBookmarks(): Flow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()

    public suspend fun toggleBookmark(calculator: CalculatorDetail, isBookmarked: Boolean) {
        if (isBookmarked) {
            bookmarkDao.deleteBookmark(calculator.id)
        } else {
            bookmarkDao.insertBookmark(
                BookmarkEntity(calculator.id, calculator.title, calculator.title)
            )
        }
    }

    public suspend fun isBookmarked(calculatorId: String): Boolean {
        return bookmarkDao.getBookmark(calculatorId) != null
    }

    public suspend fun addBookmark(calculator: CalculatorDetail) {
        bookmarkDao.insertBookmark(
            BookmarkEntity(calculator.id, calculator.title, calculator.title)
        )
    }

    public suspend fun removeBookmark(calculatorId: String) {
        bookmarkDao.deleteBookmark(calculatorId)
    }
}
