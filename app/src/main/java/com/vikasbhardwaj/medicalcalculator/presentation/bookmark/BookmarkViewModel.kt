package com.vikasbhardwaj.medicalcalculator.presentation.bookmark

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.data.local.entity.BookmarkEntity
import com.vikasbhardwaj.medicalcalculator.data.repository.BookmarkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class BookmarkViewModel @Inject constructor(
    private val repository: BookmarkRepository
) : ViewModel() {

    private val _bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkEntity>> = _bookmarks.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getBookmarks().collectLatest {
                _bookmarks.value = it
            }
        }
    }

//    fun toggleBookmark(calculator: BookmarkEntity) {
//        viewModelScope.launch {
//            repository.isBookmarked(calculator.calculatorId).collectLatest { isBookmarked ->
//                repository.toggleBookmark(calculator, isBookmarked)
//            }
//        }
//    }
}
