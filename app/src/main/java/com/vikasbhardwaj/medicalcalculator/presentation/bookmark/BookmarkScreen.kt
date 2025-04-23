package com.vikasbhardwaj.medicalcalculator.presentation.bookmark

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.vikasbhardwaj.medicalcalculator.presentation.components.ScreenWithDrawer

@Composable
fun BookmarkScreen(
    viewModel: BookmarkViewModel = hiltViewModel(),
    navController: NavHostController
) {
    val bookmarks by viewModel.bookmarks.collectAsState(emptyList())
    val isLoading by viewModel.isLoading.collectAsState(false)
    val errorMessage by viewModel.errorMessage.collectAsState(null)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    ScreenWithDrawer(
        navController = navController,
        screenTitle = "Bookmarks",
        currentRoute = currentRoute,
        showBackButton = currentRoute != "categories" // show back button if not on categories
    ) { padding ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            errorMessage != null -> {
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
                Text(
                    text = "No bookmarks available",
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }
            else -> {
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
