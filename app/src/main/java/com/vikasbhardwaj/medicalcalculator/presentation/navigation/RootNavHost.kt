package com.vikasbhardwaj.medicalcalculator.presentation.navigation

import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.google.accompanist.navigation.animation.AnimatedNavHost
import androidx.navigation.compose.composable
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

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun RootNavHost(navController: NavHostController, startDestination: String) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route.orEmpty()

    var appBarTitle by rememberSaveable { mutableStateOf("Medical Calculator") }
    var selectedItem by rememberSaveable { mutableIntStateOf(0) }

    val bottomNavItems = listOf(
        Screens.Categories,
        Screens.Bookmark,
        Screens.Account
    )

    val hideTopBarRoutes = setOf(Screens.Welcome.route, Screens.SignIn.route)
    val hideBottomBarRoutes = setOf(Screens.Welcome.route, Screens.SignIn.route)

    val showTopBar = currentRoute !in hideTopBarRoutes
    val showBottomBar = currentRoute !in hideBottomBarRoutes

    val titleMap = mapOf(
        Screens.Categories.route to "Medical Calculator",
        Screens.CalculatorList.route to "Calculators",
        Screens.Account.route to "Account",
        Screens.Bookmark.route to "Bookmarks"
    )

    LaunchedEffect(currentRoute) {
        Log.d("ScreenTracker", "Navigated to: $currentRoute")

        if (!currentRoute.contains("calculator_detail_screen")) {
            appBarTitle = titleMap[currentRoute] ?: "Medical Calculator"
        }

        selectedItem = bottomNavItems.indexOfFirst { it.route == currentRoute }
            .takeIf { it != -1 } ?: 0
    }

    Scaffold(
        topBar = {
            if (showTopBar) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = appBarTitle,
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        if (currentRoute.toString() != Screens.Categories.route) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        } else {
                            IconButton(onClick = { /* Menu action */ }) {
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
                        val selected = selectedItem == index
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    painter = painterResource(id = screen.icon),
                                    contentDescription = stringResource(id = screen.label)
                                )
                            },
                            label = { Text(stringResource(id = screen.label)) },
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0.dp)
    ) { innerPadding ->
        AnimatedNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(animationSpec = tween(300)) +
                        slideInHorizontally(animationSpec = tween(300)) { it }
            },
            exitTransition = {
                fadeOut(animationSpec = tween(300)) +
                        slideOutHorizontally(animationSpec = tween(300)) { -it }
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(300)) +
                        slideInHorizontally(animationSpec = tween(300)) { -it }
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(300)) +
                        slideOutHorizontally(animationSpec = tween(300)) { it }
            }
        ) {
            // Screens...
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
                    onSignInClick = { signInViewModel.signInWithGoogle(activity) },
                    onGuestClick = {
                        signInViewModel.signInAsGuest()
                        navController.navigate(Screens.Categories.route) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                    }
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
                    },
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
                BookmarkScreen(navController = navController)
            }
        }
    }
}
