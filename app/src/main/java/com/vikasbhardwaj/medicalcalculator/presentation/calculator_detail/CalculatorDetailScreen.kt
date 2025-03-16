package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements.*
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements.ResultCard
import dev.jeziellago.compose.markdowntext.MarkdownText
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.ui.Alignment
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun CalculatorDetailScreen(
    calculatorId: String,
    viewModel: CalculatorDetailViewModel = hiltViewModel(),
    onTitleChange: (String) -> Unit
) {
    LaunchedEffect(calculatorId) {
        viewModel.fetchCalculatorDetails(calculatorId)
        viewModel.observeBookmarkStatus(calculatorId)
    }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.calculatorDetail?.title) {
        uiState.calculatorDetail?.title?.let { onTitleChange(it) }
    }

    when {
        uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        uiState.errorMessage != null -> ErrorScreen(uiState.errorMessage, onRetry = { viewModel.fetchCalculatorDetails(calculatorId) })
        uiState.calculatorDetail != null -> CalculatorDetailTabLayout(uiState, viewModel)
    }
}

/**
 * 🎯 **Tab Layout for Calculator & Information**
 */
@Composable
fun CalculatorDetailTabLayout(uiState: CalculatorDetailUiState, viewModel: CalculatorDetailViewModel) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 🔹 **Tabs**
            TabRow(selectedTabIndex = selectedTabIndex, modifier = Modifier.weight(1f)) {
                Tab(selected = selectedTabIndex == 0, onClick = { selectedTabIndex = 0 }) {
                    Text("Calculator", modifier = Modifier.padding(16.dp))
                }
                Tab(selected = selectedTabIndex == 1, onClick = { selectedTabIndex = 1 }) {
                    Text("Information", modifier = Modifier.padding(16.dp))
                }
            }

            // 🔹 **Bookmark Icon**
            IconButton(onClick = { viewModel.toggleBookmark() }) {
                Icon(
                    imageVector = if (uiState.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark"
                )
            }
        }

        // 🔹 **Tab Content**
        when (selectedTabIndex) {
            0 -> CalculatorDetailContent(uiState, viewModel) // Calculator UI
            1 -> InformationContent(uiState) // Markdown Information
        }
    }
}

/**
 * 🎯 **Markdown Information Tab**
 */
@Composable
fun InformationContent(uiState: CalculatorDetailUiState) {
    val description = uiState.calculatorDetail?.description ?: "No information available."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        MarkdownText(markdown  = description)
    }
}

@Composable
fun CalculatorDetailContent(uiState: CalculatorDetailUiState, viewModel: CalculatorDetailViewModel) {
    val calculator = uiState.calculatorDetail!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = calculator.title, style = MaterialTheme.typography.headlineMedium)

        // 🔹 **Dynamic Field Rendering**
        calculator.fields.forEach { field ->
            when (field.type) {
                "text" -> TextInputField(field, uiState, viewModel)
                "number" -> NumberInputField(field, uiState, viewModel)
                "select" -> DropdownField(field, uiState, viewModel)
                "switch" -> SwitchField(field, uiState, viewModel)
                "radio" -> RadioField(field, uiState, viewModel)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔹 **Calculate Button**
        Button(
            onClick = { viewModel.calculateResult() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Calculate")
        }

        // 🔹 **Result & Interpretation**
        uiState.result?.let { result ->
            Spacer(modifier = Modifier.height(16.dp))
            ResultCard(result, uiState.interpretation)
        }
    }
}

@Composable
fun ErrorScreen(errorMessage: String?, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = errorMessage ?: "Unknown error", color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text(text = "Retry")
        }
    }
}

