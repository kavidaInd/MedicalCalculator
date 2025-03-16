package com.vikasbhardwaj.medicalcalculator.presentation.bookmark

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.vikasbhardwaj.medicalcalculator.data.local.entity.CalculatorEntity

@Composable
fun BookmarkScreen(viewModel: BookmarkViewModel = hiltViewModel()) {
    val bookmarks = viewModel.bookmarks.collectAsState().value // Correct usage

    Scaffold { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
//            items(bookmarks) { bookmark -> // Now bookmarks is a List<BookmarkEntity>
//                CalculatorListItem(
//                    calculator = CalculatorEntity(
//                        id = bookmark.calculatorId,
//                        name = bookmark.calculatorName,
//                        categoryId = bookmark.calculatorId
//                    ),
//                    isBookmarked = true,
//                    onBookmarkClick = { viewModel.toggleBookmark(bookmark) }
//                )
//            }
        }
    }
}
