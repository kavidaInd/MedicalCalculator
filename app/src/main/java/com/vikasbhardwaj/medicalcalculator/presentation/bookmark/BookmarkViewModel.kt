package com.vikasbhardwaj.medicalcalculator.presentation.bookmark

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.data.local.entity.BookmarkEntity
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.CalculatorDetail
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

    private val _isLoading = MutableStateFlow(false) // ✅ Added loading state
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadBookmarks()
    }

    /**
     * Loads bookmarks from the repository and updates the state.
     */
    private fun loadBookmarks() {
        viewModelScope.launch {
            _isLoading.value = true // Start loading
            try {
                repository.getBookmarks().collectLatest { bookmarkList ->
                    _bookmarks.value = bookmarkList
                }
            } catch (e: Exception) {
                Timber.e(e, "Error loading bookmarks")
                _errorMessage.value = "Failed to load bookmarks. Please try again."
            } finally {
                _isLoading.value = false // End loading
            }
        }
    }

    /**
     * Toggles the bookmark state for a given calculator.
     */
    fun toggleBookmark(calculator: BookmarkEntity) {
        viewModelScope.launch {
            try {
                val isBookmarked = repository.isBookmarked(calculator.calculatorId)

                if (isBookmarked) {
                    repository.removeBookmark(calculator.calculatorId)
                    Timber.d("Removed bookmark for calculator ID: ${calculator.calculatorId}")
                } else {
                    repository.addBookmark(
                        CalculatorDetail(
                            id = calculator.calculatorId,
                            title = calculator.calculatorName,
                            description = "",
                            formula = "",
                            resultUnit = "",
                            fields = emptyList(),
                            interpretations = emptyList()
                        )
                    )
                    Timber.d("Added bookmark for calculator ID: ${calculator.calculatorId}")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error toggling bookmark for calculator ID: ${calculator.calculatorId}")
                _errorMessage.value = "Failed to update bookmark. Please try again."
            }
        }
    }
}