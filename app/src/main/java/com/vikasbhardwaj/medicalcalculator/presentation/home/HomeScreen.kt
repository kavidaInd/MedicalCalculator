package com.vikasbhardwaj.medicalcalculator.presentation.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.presentation.categories.CategoriesViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.categories.DebouncedEffect
import com.vikasbhardwaj.medicalcalculator.presentation.components.ScreenWithDrawer
import com.vikasbhardwaj.medicalcalculator.presentation.navigation.Screens

@Composable
fun HomeScreen(
    navController: NavHostController,
    isPro: Boolean,
    mostUsedCalculators: List<Calculator>,
    onUpgradeClick: () -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val uiState by viewModel.uiState.collectAsState()

    var searchQuery by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }

    val displayedCalculators = if (searchQuery.text.isBlank()) mostUsedCalculators else uiState.searchedCalculators

    DebouncedEffect(searchQuery.text) { query ->
        if (query.isBlank()) viewModel.clearSearch()
        else viewModel.searchCalculators(query)
    }

    ScreenWithDrawer(
        navController = navController,
        screenTitle = "MedCalc Medical Calculator",
        currentRoute = currentRoute,
        showBackButton = false
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                com.vikasbhardwaj.medicalcalculator.presentation.categories.SearchBar(searchQuery) {
                    searchQuery = it
                }
            }

            if (searchQuery.text.isBlank()) {
                item {
                    HomeGrid(navController = navController)
                }

                if (!isPro) {
                    item {
                        UpgradeCard(onClick = onUpgradeClick)
                    }
                }

                item {
                    Text(
                        text = "Top Most Used Calculators",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            } else {
                item {
                    Text(
                        text = "Search Results",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(4.dp)) }

            when {
                uiState.isLoading -> item {
                    CircularProgressIndicator()
                }

                searchQuery.text.isNotBlank() && displayedCalculators.isEmpty() -> item {
                    Text(
                        "No calculators found.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                else -> items(displayedCalculators) { calculator ->
                    CalculatorListItem(
                        calculator = calculator,
                        navController = navController,
                        isPro = isPro
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorListItem(
    calculator: Calculator,
    navController: NavHostController,
    isPro: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (calculator.isPro == true && !isPro) {
                    navController.navigate(Screens.UpgradeToPro.route)
                } else {
                    navController.navigate(Screens.CalculatorDetail.createRoute(calculator.id))
                }
            }
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(calculator.name, style = MaterialTheme.typography.bodyLarge)
            if (calculator.isPro == true) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Default.Star,
                    contentDescription = "Pro",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun UpgradeCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.extraLarge,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Upgrade to Pro", style = MaterialTheme.typography.titleMedium)
                Text("Access all calculators and all features", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun HomeGrid(navController: NavHostController) {
    val buttons = listOf(
        Triple("Categories", Icons.Default.GridView, Screens.Categories.route),
        Triple("Bookmarks", Icons.Default.Bookmark, Screens.Bookmark.route),
        Triple("Profile", Icons.Default.Person, Screens.Account.route),
        Triple("Settings", Icons.Default.Settings, Screens.Settings.route),
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 260.dp)
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false
    ) {
        items(buttons) { (label, icon, route) ->
            HomeNavItem(label = label, icon = icon) {
                navController.navigate(route)
            }
        }
    }
}

@Composable
private fun HomeNavItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Surface(
            tonalElevation = 6.dp,
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(80.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(36.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}
