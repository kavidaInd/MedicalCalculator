package com.vikasbhardwaj.medicalcalculator.presentation.categories

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.vikasbhardwaj.medicalcalculator.R
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category
import com.vikasbhardwaj.medicalcalculator.presentation.SubscriptionStatusViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.components.DrawerContent
import com.vikasbhardwaj.medicalcalculator.presentation.components.ErrorView
import com.vikasbhardwaj.medicalcalculator.presentation.components.LoadingView
import com.vikasbhardwaj.medicalcalculator.presentation.components.TopAppBarWithMenu
import com.vikasbhardwaj.medicalcalculator.presentation.navigation.Screens
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

@Composable
fun CategoriesScreen(
    onCategoryClicked: (Category) -> Unit,
    onCalculatorClicked: (Calculator) -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
    subscriptionStatusViewModel: SubscriptionStatusViewModel = hiltViewModel(),
    navController: NavHostController
    ) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }
    val isPro by subscriptionStatusViewModel.isPro.collectAsState()

    DebouncedEffect(searchQuery.text) { query ->
        if (query.isBlank()) viewModel.clearSearch() else viewModel.searchCalculators(query)
    }

    val displayedCalculators = if (searchQuery.text.isBlank()) emptyList() else uiState.searchedCalculators

    Column(modifier = Modifier.fillMaxSize()) {
        SearchBar(searchQuery) { searchQuery = it }

        when {
            uiState.isLoading -> LoadingView()
            uiState.errorMessage != null -> ErrorView(stringResource(uiState.errorMessage ?: R.string.server_error))
            searchQuery.text.isNotBlank() && displayedCalculators.isEmpty() -> ErrorView(stringResource(R.string.no_results))
            else -> {
                AnimatedVisibility(searchQuery.text.isNotBlank() && displayedCalculators.isNotEmpty()) {
                    CalculatorList(
                        calculators = displayedCalculators,
                        isPro = isPro, // from your SubscriptionStatusViewModel
                        onCalculatorClicked = onCalculatorClicked,
                        onProRequired = { navController.navigate(Screens.UpgradeToPro.route) }
                    )
                }
                AnimatedVisibility(searchQuery.text.isBlank()) {
                    CategoryList(categories = uiState.categories, onCategoryClicked = onCategoryClicked)
                }
            }
        }
    }
}

@Composable
fun CategoriesScreenWithDrawer(
    navController: NavHostController,
    onCategoryClicked: (Category) -> Unit,
    onCalculatorClicked: (Calculator) -> Unit,
    onDrawerItemClicked: (String) -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
    subscriptionStatusViewModel: SubscriptionStatusViewModel = hiltViewModel()
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isPro by subscriptionStatusViewModel.isPro.collectAsState()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(scope, drawerState, onDrawerItemClicked, currentRoute)
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBarWithMenu(scope, drawerState)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                CategoriesScreen(
                    onCategoryClicked = onCategoryClicked,
                    onCalculatorClicked = { calculator ->
                        if (!calculator.isPro!! || isPro) {
                            onCalculatorClicked(calculator)
                        } else {
                            navController.navigate("upgrade_to_pro_screen")
                        }
                    },
                    viewModel = viewModel,
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun SearchBar(value: TextFieldValue, onValueChange: (TextFieldValue) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text(stringResource(R.string.search_placeholder)) },
        singleLine = true,
        trailingIcon = {
            if (value.text.isNotBlank()) {
                IconButton(onClick = { onValueChange(TextFieldValue("")) }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
            cursorColor = MaterialTheme.colorScheme.primary
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun CalculatorList(
    calculators: List<Calculator>,
    isPro: Boolean,
    onCalculatorClicked: (Calculator) -> Unit,
    onProRequired: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(calculators) { calculator ->
            CalculatorItem(
                calculator = calculator,
                isPro = isPro,
                onCalculatorClicked = onCalculatorClicked,
                onProRequired = onProRequired
            )
        }
    }
}


@Composable
fun CalculatorItem(
    calculator: Calculator,
    isPro: Boolean,
    onCalculatorClicked: (Calculator) -> Unit,
    onProRequired: () -> Unit
) {
    val isProItem = calculator.isPro == true
    val showLock = isProItem && !isPro

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (showLock) {
                    onProRequired()
                } else {
                    onCalculatorClicked(calculator)
                }
            },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = calculator.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (isProItem) {
                    Icon(
                        painter = painterResource(id = R.drawable.lock_24px), // Crown icon in drawable
                        contentDescription = stringResource(R.string.pro_calculator),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = calculator.description ?: stringResource(R.string.no_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
fun CategoryList(categories: List<Category>, onCategoryClicked: (Category) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            CategoryItem(category, onCategoryClicked)
        }
    }
}

@Composable
fun CategoryItem(category: Category, onCategoryClicked: (Category) -> Unit) {
    val icon = when (category.name) {
        "Drinks" -> Icons.Default.LocalCafe
        "Furniture" -> Icons.Default.Weekend
        "Baby & Kids" -> Icons.Default.ChildCare
        "Women" -> Icons.Default.Female
        "Men" -> Icons.Default.Male
        "Retail" -> Icons.Default.Store
        "Electronic" -> Icons.Default.ElectricalServices
        "Automobile" -> Icons.Default.DirectionsCar
        "Life Style" -> Icons.Default.Spa
        "Shoes" -> Icons.Default.Checkroom
        "Health" -> Icons.Default.HealthAndSafety
        "Entertainment" -> Icons.Default.Movie
        else -> Icons.Default.HealthAndSafety
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCategoryClicked(category) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = category.name,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun DebouncedEffect(query: String, onQueryChange: (String) -> Unit) {
    LaunchedEffect(query) {
        delay(300)
        onQueryChange(query)
    }
}

@Preview(showBackground = true)
@Composable
fun CategoriesScreenPreview() {
    MedCalTheme {
        CategoriesScreen(
            onCategoryClicked = {},
            onCalculatorClicked = {},
            navController = TODO()
        )
    }
}