package com.vikasbhardwaj.medicalcalculator.presentation.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vikasbhardwaj.medicalcalculator.R
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category

@Composable
fun CategoriesScreen(
    onCategoryClicked: (Category) -> Unit,
    onCalculatorClicked: (Calculator) -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery = remember { mutableStateOf("") }

    val displayedCalculators = if (searchQuery.value.isBlank()) {
        emptyList()
    } else {
        uiState.searchedCalculators
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TextField(
            value = searchQuery.value,
            onValueChange = {
                searchQuery.value = it
                if (it.isNotBlank()) {
                    viewModel.searchCalculators(it)
                } else {
                    viewModel.clearSearch() // Clear results when search is empty
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            placeholder = { Text(text = "Search calculators...") }
        )

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = stringResource(R.string.server_error))
                }
            }
            searchQuery.value.isNotBlank() && displayedCalculators.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "No results found")
                }
            }
            searchQuery.value.isNotBlank() -> {
                LazyColumn {
                    items(displayedCalculators) { calculator ->
                        CalculatorItem(calculator, onCalculatorClicked)
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3), // 3 Columns
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.categories) { category ->
                        CategoryItem(category, onCategoryClicked)
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorItem(calculator: Calculator, onCalculatorClicked: (Calculator) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCalculatorClicked(calculator) }
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = calculator.name,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = calculator.description ?: "No description available",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CategoryItem(category: Category, onCategoryClicked: (Category) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onCategoryClicked(category) },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
