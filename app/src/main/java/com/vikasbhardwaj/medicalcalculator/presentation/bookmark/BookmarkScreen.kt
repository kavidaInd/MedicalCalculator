package com.vikasbhardwaj.medicalcalculator.presentation.bookmark

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@Composable
fun BookmarkScreen(
    viewModel: BookmarkViewModel = hiltViewModel(),
    navController: NavController // ✅ Add this
) {
    val bookmarks by viewModel.bookmarks.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false) // Example for loading state
    val errorMessage by viewModel.errorMessage.collectAsState(null) // Example for error state

    Scaffold { padding ->
        when {
            isLoading -> {
                // Loading state
                CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    color = Color.Blue
                )
            }
            errorMessage != null -> {
                // Error state
                Text(
                    text = errorMessage ?: "An error occurred",
                    color = Color.Red,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
            bookmarks.isEmpty() -> {
                // Empty state
                Text(
                    text = "No bookmarks available",
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
            else -> {
                // Success state
                LazyColumn(modifier = Modifier.padding(padding)) {
                    items(bookmarks) { bookmark ->
                        CalculatorListItem(
                            calculator = bookmark.toCalculator(),
                            isBookmarked = true,
                            onBookmarkClick = { viewModel.toggleBookmark(bookmark) },
                            onItemClick = {
                                navController.navigate("calculator_detail_screen/${bookmark.calculatorId}")
                            }
                        )
                    }
                }
            }
        }
    }
}