package com.vikasbhardwaj.medicalcalculator.presentation.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.vikasbhardwaj.medicalcalculator.presentation.account.AccountScreen
import com.vikasbhardwaj.medicalcalculator.presentation.account.AccountViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.bookmark.BookmarkScreen
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailScreen
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_list.CalculatorListScreen
import com.vikasbhardwaj.medicalcalculator.presentation.categories.CategoriesScreen
import com.vikasbhardwaj.medicalcalculator.presentation.sign_in.SignInScreen
import com.vikasbhardwaj.medicalcalculator.presentation.sign_in.SignInViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.util.findActivity
import com.vikasbhardwaj.medicalcalculator.presentation.welcome.WelcomeScreen
import com.vikasbhardwaj.medicalcalculator.presentation.welcome.WelcomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RootNavHost(navController: NavHostController, startDestination: String) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = remember { derivedStateOf { currentBackStackEntry?.destination?.route } }

    var appBarTitle by rememberSaveable { mutableStateOf("Medical Calculator") }
    var selectedItem by rememberSaveable { mutableIntStateOf(0) }

    val bottomNavItems = listOf(
        Screens.Categories,
        Screens.Bookmark,
        Screens.Account
    )

    val hideTopBarRoutes = setOf(Screens.Welcome.route, Screens.SignIn.route)
    val hideBottomBarRoutes = setOf(Screens.Welcome.route, Screens.SignIn.route)

    val showTopBar by remember(currentRoute.value) {
        derivedStateOf { currentRoute.value !in hideTopBarRoutes }
    }

    val showBottomBar by remember(currentRoute.value) {
        derivedStateOf { currentRoute.value !in hideBottomBarRoutes }
    }

    val titleMap = mapOf(
        Screens.Categories.route to "Calculator Categories",
        Screens.CalculatorList.route to "Calculators",
        Screens.CalculatorDetail.route to "Calculator Detail",
        Screens.Account.route to "Account",
        Screens.Bookmark.route to "Bookmarks"
    )

    // Ensure appBarTitle updates dynamically
    LaunchedEffect(currentRoute.value) {
        appBarTitle = titleMap[currentRoute.value] ?: "Medical Calculator"
        selectedItem = bottomNavItems.indexOfFirst { it.route == currentRoute.value }
            .takeIf { it != -1 } ?: 0
    }

    Scaffold(
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = { Text(appBarTitle) },
                    navigationIcon = {
                        if (currentRoute.value != Screens.Categories.route) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        } else {
                            IconButton(onClick = { /* Handle menu or drawer */ }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEachIndexed { index, screen ->
                        NavigationBarItem(
                            icon = { Icon(painter = painterResource(id = screen.icon), contentDescription = stringResource(id = screen.label)) },
                            label = { Text(text = stringResource(id = screen.label)) },
                            selected = selectedItem == index,
                            onClick = {
                                selectedItem = index
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screens.Welcome.route) {
                val welcomeViewModel: WelcomeViewModel = hiltViewModel()
                WelcomeScreen(
                    onDoneClicked = {
                        welcomeViewModel.saveOnboardingState(true)
                        navController.navigate(Screens.SignIn.route) {
                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screens.SignIn.route) {
                val signInViewModel: SignInViewModel = hiltViewModel()
                val uiState by signInViewModel.uiState.collectAsState()
                val context = LocalContext.current
                val activity = context.findActivity()

                LaunchedEffect(uiState.isLoggedIn) {
                    if (uiState.isLoggedIn) {
                        Toast.makeText(context, "Sign-in successful!", Toast.LENGTH_SHORT).show()
                        navController.navigate(Screens.Categories.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                        signInViewModel.resetState()
                    }
                }

                SignInScreen(
                    uiState = uiState,
                    onSignInClick = { signInViewModel.signInWithGoogle(activity) }
                )
            }

            composable(Screens.Account.route) {
                val accountViewModel: AccountViewModel = hiltViewModel()
                val uiState by accountViewModel.uiState.collectAsState()
                AccountScreen(
                    userData = uiState.userData,
                    isLoading = uiState.isLoading,
                    showDialog = uiState.showDialog,
                    onLogOutClicked = {
                        accountViewModel.logOut()
                        navController.navigate(Screens.SignIn.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                    },
                    onDeleteAccountClicked = {
                        accountViewModel.deleteAccount()
                    },
                    changeShowDialogValue = { showDialog ->
                        accountViewModel.changeShowDialogValue(showDialog)
                    }
                )
            }

            composable(Screens.Categories.route) {
                CategoriesScreen(
                    onCategoryClicked = { category ->
                        navController.navigate(Screens.CalculatorList.createRoute(category.slug))
                    },
                    onCalculatorClicked = { calculator ->
                        navController.navigate(Screens.CalculatorDetail.createRoute(calculator.id))
                    }
                )
            }

            composable(
                route = Screens.CalculatorList.route,
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStackEntry ->
                val category = backStackEntry.arguments?.getString("category") ?: ""
                CalculatorListScreen(
                    category = category,
                    onCalculatorClicked = { calculatorId ->
                        navController.navigate(Screens.CalculatorDetail.createRoute(calculatorId))
                    }
                )
            }

            composable(
                route = Screens.CalculatorDetail.route,
                arguments = listOf(navArgument("calculatorId") { type = NavType.StringType })
            ) { backStackEntry ->
                val calculatorId = backStackEntry.arguments?.getString("calculatorId") ?: ""
                CalculatorDetailScreen(
                    calculatorId = calculatorId,
                    onTitleChange = { title -> appBarTitle = title }
                )
            }

            composable(Screens.Bookmark.route) {
                BookmarkScreen()
            }
        }
    }
}
