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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vikasbhardwaj.medicalcalculator.R
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Category
import com.vikasbhardwaj.medicalcalculator.presentation.components.ErrorView
import com.vikasbhardwaj.medicalcalculator.presentation.components.LoadingView
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CategoriesScreen(
    onCategoryClicked: (Category) -> Unit,
    onCalculatorClicked: (Calculator) -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var searchQuery by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }

    DebouncedEffect(searchQuery.text) { query ->
        if (query.isBlank()) viewModel.clearSearch() else viewModel.searchCalculators(query)
    }

    val displayedCalculators = if (searchQuery.text.isBlank()) emptyList() else uiState.searchedCalculators

    Column(modifier = Modifier.fillMaxSize()) {
        SearchBar(searchQuery) { searchQuery = it }

        when {
            uiState.isLoading -> LoadingView()
            uiState.errorMessage != null -> ErrorView(message = stringResource(uiState.errorMessage ?: R.string.server_error))
            searchQuery.text.isNotBlank() && displayedCalculators.isEmpty() -> ErrorView(message = stringResource(R.string.no_results))
            else -> {
                AnimatedVisibility(visible = searchQuery.text.isNotBlank() && displayedCalculators.isNotEmpty()) {
                    CalculatorList(calculators = displayedCalculators, onCalculatorClicked = onCalculatorClicked)
                }
                AnimatedVisibility(visible = searchQuery.text.isBlank()) {
                    CategoryList(categories = uiState.categories, onCategoryClicked = onCategoryClicked)
                }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreenWithDrawer(
    onCategoryClicked: (Category) -> Unit,
    onCalculatorClicked: (Calculator) -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(scope = scope, drawerState = drawerState)
        },
        content = {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("MedCalc Pro") },
                        navigationIcon = {
                            IconButton(onClick = {
                                scope.launch { drawerState.open() }
                            }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    CategoriesScreen(
                        onCategoryClicked = onCategoryClicked,
                        onCalculatorClicked = onCalculatorClicked,
                        viewModel = viewModel
                    )
                }
            }
        }
    )
}

@Composable
fun DrawerContent(scope: CoroutineScope, drawerState: DrawerState) {
    ModalDrawerSheet {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(20.dp)
            ) {
                Text(
                    text = "MedCalc Pro",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            HorizontalDivider()
            val drawerItems = listOf(
                Icons.Default.Home to "Home",
                Icons.Default.Bookmark to "Bookmarks",
                Icons.Default.AccountCircle to "Account"
            )
            drawerItems.forEach { (icon, label) ->
                NavigationDrawerItem(
                    label = { Text(label) },
                    selected = false,
                    onClick = { scope.launch { drawerState.close() } },
                    icon = { Icon(icon, contentDescription = label) }
                )
            }
        }
    }
}

@Composable
fun CalculatorList(
    calculators: List<Calculator>,
    onCalculatorClicked: (Calculator) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(calculators) { calculator ->
            CalculatorItem(calculator, onCalculatorClicked)
        }
    }
}

@Composable
fun CategoryList(
    categories: List<Category>,
    onCategoryClicked: (Category) -> Unit
) {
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
fun CalculatorItem(calculator: Calculator, onCalculatorClicked: (Calculator) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCalculatorClicked(calculator) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = calculator.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = calculator.description ?: stringResource(R.string.no_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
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
            onCalculatorClicked = {}
        )
    }
}

@Composable
fun CategoryItem(category: Category, onCategoryClicked: (Category) -> Unit) {
    val categoryIcon = when (category.name) {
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
                imageVector = categoryIcon,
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
