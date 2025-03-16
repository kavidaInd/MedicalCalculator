package com.vikasbhardwaj.medicalcalculator.presentation.bookmark

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun BookmarkScreen(viewModel: BookmarkViewModel = hiltViewModel()) {
    val bookmarks = viewModel.bookmarks.collectAsState(emptyList())

    Scaffold { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(bookmarks.value) { bookmark ->
                CalculatorListItem(
                    calculator = bookmark.toCalculator(),
                    isBookmarked = true,
                    onBookmarkClick = { viewModel.toggleBookmark(bookmark) }
                )
            }
        }
    }
}
