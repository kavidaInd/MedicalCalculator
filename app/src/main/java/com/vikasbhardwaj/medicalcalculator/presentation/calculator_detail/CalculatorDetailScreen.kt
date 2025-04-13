package com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.elements.*
import dev.jeziellago.compose.markdowntext.MarkdownText
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Field
import timber.log.Timber

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CalculatorDetailScreen(
    calculatorId: String,
    viewModel: CalculatorDetailViewModel = hiltViewModel(),
    onTitleChange: (String) -> Unit
) {
    LaunchedEffect(calculatorId) {
        viewModel.fetchCalculatorDetails(calculatorId)
    }

    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.calculatorDetail?.title) {
        uiState.calculatorDetail?.title?.let { onTitleChange(it) }
    }

    when {
        uiState.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        uiState.errorMessage != null -> ErrorScreen(uiState.errorMessage, onRetry = { viewModel.fetchCalculatorDetails(calculatorId) })
        uiState.calculatorDetail != null -> CalculatorDetailTabLayout(uiState, viewModel)
        else -> Text("No data available", modifier = Modifier.padding(16.dp))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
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
            TabRow(selectedTabIndex = selectedTabIndex, modifier = Modifier.weight(1f), contentColor = MaterialTheme.colorScheme.primary) {
                Tab(selected = selectedTabIndex == 0, onClick = { selectedTabIndex = 0 }) {
                    Text("Calculator", modifier = Modifier.padding(16.dp))
                }
                Tab(selected = selectedTabIndex == 1, onClick = { selectedTabIndex = 1 }) {
                    Text("Information", modifier = Modifier.padding(16.dp))
                }
            }
        }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = calculator.title, style = MaterialTheme.typography.headlineMedium)

        if (calculator.fields.isEmpty()) {
            Text("No input fields available.", modifier = Modifier.padding(16.dp))
        } else {
            calculator.fields.forEach { field ->
                if (uiState.isFieldVisible(field)) {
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
                        else -> Text("Unsupported input type: ${field.type}", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.calculateResult()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Calculate")
        }

        LaunchedEffect(uiState.result) {
            if (!uiState.result.isNullOrEmpty()) {
                coroutineScope.launch {
                    scrollState.animateScrollTo(scrollState.maxValue)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!uiState.result.isNullOrEmpty()) {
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
        Text(text = errorMessage ?: "Unknown error", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) {
            Text(text = "Retry")
        }
    }
}