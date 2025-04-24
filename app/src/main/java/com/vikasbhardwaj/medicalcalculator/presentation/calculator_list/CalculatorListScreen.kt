package com.vikasbhardwaj.medicalcalculator.presentation.calculator_list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.vikasbhardwaj.medicalcalculator.R
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.presentation.SubscriptionStatusViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.components.ScreenWithDrawer
import com.vikasbhardwaj.medicalcalculator.presentation.navigation.Screens

@Composable
fun CalculatorListScreen(
    category: String,
    onCalculatorClicked: (String) -> Unit,
    navController: NavHostController,
    viewModel: CalculatorListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val subscriptionViewModel: SubscriptionStatusViewModel = hiltViewModel()
    val isPro by subscriptionViewModel.isPro.collectAsState(initial = false)

    LaunchedEffect(category) {
        viewModel.fetchCalculators(category)
    }

    ScreenWithDrawer(
        navController = navController,
        screenTitle = category.replaceFirstChar { it.uppercase() },
        currentRoute = Screens.CalculatorList.createRoute(category),
        showBackButton = true
    ) { innerPadding ->

        when {
            uiState.isLoading -> {
                LoadingState(modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding))
            }

            uiState.errorMessage != null -> {
                ErrorState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    errorMessage = uiState.errorMessage?.let { stringResource(id = it) }
                        ?: stringResource(R.string.server_error),
                    onRetry = { viewModel.fetchCalculators(category) }
                )
            }

            uiState.calculators.isNotEmpty() -> {
                CalculatorList(
                    calculators = uiState.calculators,
                    isSubscribed = isPro,
                    onCalculatorClicked = onCalculatorClicked,
                    onUpgradeRequired = {
                        navController.navigate(Screens.UpgradeToPro.route)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            else -> {
                EmptyState(modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding))
            }
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp),
            strokeWidth = 4.dp
        )
    }
}

@Composable
fun ErrorState(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text(text = stringResource(R.string.refresh))
        }
    }
}


@Composable
fun CalculatorList(
    calculators: List<Calculator>,
    isSubscribed: Boolean,
    onCalculatorClicked: (String) -> Unit,
    onUpgradeRequired: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(calculators) { calculator ->
            CalculatorCard(
                calculator = calculator,
                onCalculatorClicked = onCalculatorClicked,
                isSubscribed = isSubscribed,
                onUpgradeRequired = onUpgradeRequired
            )
        }
    }
}

@Composable
fun EmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.no_calculators_available),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CalculatorCard(
    calculator: Calculator,
    onCalculatorClicked: (String) -> Unit,
    isSubscribed: Boolean,
    onUpgradeRequired: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (calculator.isPro == true && !isSubscribed) {
                    onUpgradeRequired()
                } else {
                    onCalculatorClicked(calculator.id)
                }
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = calculator.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = calculator.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (calculator.isPro == true && !isSubscribed) {
                Icon(
                    painter = painterResource(id = R.drawable.lock_24px), // Crown icon in drawable
                    contentDescription = stringResource(R.string.pro_calculator),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
