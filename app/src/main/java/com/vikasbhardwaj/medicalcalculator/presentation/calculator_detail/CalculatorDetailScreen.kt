package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements.*
import dev.jeziellago.compose.markdowntext.MarkdownText
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme
import com.vikasbhardwaj.medicalcalculator.presentation.components.ScreenWithDrawer

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalculatorDetailScreen(
    calculatorId: String,
    viewModel: CalculatorDetailViewModel = hiltViewModel(),
    onTitleChange: (String) -> Unit,
    navController: NavHostController
) {
    // Use ScreenWithDrawer for the screen's layout
    ScreenWithDrawer(
        navController = navController,
        screenTitle = "Calculator Detail",
        currentRoute = "calculatorDetail", // or your appropriate route
        showBackButton = true,
        content = { paddingValues ->
            MedCalTheme {
                LaunchedEffect(calculatorId) {
                    viewModel.fetchCalculatorDetails(calculatorId)
                }

                val uiState by viewModel.uiState.collectAsState()

                LaunchedEffect(uiState.calculatorDetail?.title) {
                    uiState.calculatorDetail?.title?.let { onTitleChange(it) }
                }

                when {
                    uiState.isLoading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                    uiState.errorMessage != null -> ErrorScreen(
                        errorMessage = uiState.errorMessage,
                        onRetry = { viewModel.fetchCalculatorDetails(calculatorId) }
                    )
                    uiState.calculatorDetail != null -> CalculatorDetailTabLayout(uiState, viewModel, paddingValues)
                    else -> Text(
                        "No data available",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalculatorDetailTabLayout(
    uiState: CalculatorDetailUiState,
    viewModel: CalculatorDetailViewModel,
    paddingValues: PaddingValues
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
        // Tab Layout and Bookmark Button in a Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab Layout
            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.weight(1f),  // Take all available space for tabs
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 }
                ) {
                    Text(
                        "Calculator",
                        modifier = Modifier.padding(16.dp),
                        color = if (selectedTabIndex == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 }
                ) {
                    Text(
                        "Information",
                        modifier = Modifier.padding(16.dp),
                        color = if (selectedTabIndex == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Bookmark Button placed after the tabs
            IconButton(
                onClick = { viewModel.toggleBookmark() },
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(end = 8.dp)  // Add padding to prevent clipping
            ) {
                Icon(
                    imageVector = if (uiState.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = if (uiState.isBookmarked) "Remove Bookmark" else "Add Bookmark"
                )
            }
        }

        // Switch between Calculator and Information tabs
        when (selectedTabIndex) {
            0 -> CalculatorDetailContent(uiState, viewModel)
            1 -> InformationContent(uiState)
        }
    }
}


@Composable
fun InformationContent(uiState: CalculatorDetailUiState) {
    val description = uiState.calculatorDetail?.description ?: "No information available."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Surface(color = MaterialTheme.colorScheme.background) {
            MarkdownText(markdown = description)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalculatorDetailContent(uiState: CalculatorDetailUiState, viewModel: CalculatorDetailViewModel) {
    val calculator = uiState.calculatorDetail ?: return
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = calculator.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (calculator.fields.isEmpty()) {
            Text(
                "No input fields available.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            calculator.fields.forEach { field ->
                if (uiState.isFieldVisible(field)) {
                    RenderField(field, uiState, viewModel)
                }
            }
        }

        // Calculate Button
        Button(
            onClick = {
                keyboardController?.hide() // Hide the keyboard
                viewModel.calculateResult()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Calculate")
        }

        // Auto-scroll to bottom if result appears
        LaunchedEffect(uiState.result) {
            if (!uiState.result.isNullOrEmpty()) {
                coroutineScope.launch {
                    scrollState.animateScrollTo(scrollState.maxValue)
                }
            }
        }

        // Result Section
        if (!uiState.result.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ResultCard(uiState.result, uiState.interpretation)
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
        Text(
            text = errorMessage ?: "Unknown error",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text(text = "Retry")
        }
    }
}

@Composable
fun RenderField(field: Field, uiState: CalculatorDetailUiState, viewModel: CalculatorDetailViewModel) {
    when (field.type.lowercase()) {
        "text" -> TextInputField(field, uiState, viewModel)
        "number" -> NumberInputField(field, uiState, viewModel)
        "select" -> DropdownField(field, uiState, viewModel)
        "switch" -> SwitchField(field, uiState, viewModel)
        "radio" -> RadioField(field, uiState, viewModel)
        "slider" -> SliderField(field, uiState, viewModel)
        "label" -> LabelField(field)
        "date" -> DateField(field, uiState, viewModel)
        "multiselect" -> MultiSelectField(field, uiState, viewModel)
        "repeatable" -> RepeatableField(field, uiState, viewModel)
        else -> Text(
            "Unsupported input type: ${field.type}",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
