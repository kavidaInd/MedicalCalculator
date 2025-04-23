package com.vikasbhardwaj.medicalcalculator.presentation.navigation

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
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
import com.vikasbhardwaj.medicalcalculator.presentation.bookmark.BookmarkViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_detail.CalculatorDetailScreen
import com.vikasbhardwaj.medicalcalculator.presentation.calculator_list.CalculatorListScreen
import com.vikasbhardwaj.medicalcalculator.presentation.categories.CategoriesScreenWithDrawer
import com.vikasbhardwaj.medicalcalculator.presentation.information.InformationScreen
import com.vikasbhardwaj.medicalcalculator.presentation.settings.SettingsScreen
import com.vikasbhardwaj.medicalcalculator.presentation.sign_in.SignInScreen
import com.vikasbhardwaj.medicalcalculator.presentation.sign_in.SignInViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.upgrade.SubscriptionViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.upgrade.UpgradeToProScreen
import com.vikasbhardwaj.medicalcalculator.presentation.util.findActivity
import com.vikasbhardwaj.medicalcalculator.presentation.welcome.WelcomeScreen
import com.vikasbhardwaj.medicalcalculator.presentation.welcome.WelcomeViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RootNavHost(navController: NavHostController, startDestination: String) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route.orEmpty()

    var selectedItem by rememberSaveable { mutableIntStateOf(0) }

    val bottomNavItems = listOf(
        Screens.Categories,
        Screens.Bookmark,
        Screens.Account
    )

    val hideBottomBarRoutes = setOf(Screens.Welcome.route, Screens.SignIn.route)
    val showBottomBar = currentRoute !in hideBottomBarRoutes

    LaunchedEffect(currentRoute) {
        selectedItem = bottomNavItems.indexOfFirst { it.route == currentRoute }
            .takeIf { it != -1 } ?: 0
    }

    Scaffold(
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
    ) { innerPadding->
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
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = true
                            }
                        }
                    },
                    onDeleteAccountClicked = {
                        accountViewModel.deleteAccount()
                    },
                    changeShowDialogValue = { showDialog ->
                        accountViewModel.changeShowDialogValue(showDialog)
                    },
                    navController = navController
                )
            }

            composable(Screens.Categories.route) {
                CategoriesScreenWithDrawer(
                    onCategoryClicked = { category ->
                        navController.navigate(Screens.CalculatorList.createRoute(category.slug))
                    },
                    onCalculatorClicked = { calculator ->
                        navController.navigate(Screens.CalculatorDetail.createRoute(calculator.id))
                    },
                    onDrawerItemClicked = { route ->
                        navController.navigate(route) {
                            popUpTo(Screens.Categories.route) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    navController = navController,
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
                    navController = navController,
                )
            }

            composable(
                route = Screens.CalculatorDetail.route,
                arguments = listOf(navArgument("calculatorId") { type = NavType.StringType })
            ) { backStackEntry ->
                val calculatorId = backStackEntry.arguments?.getString("calculatorId") ?: ""
                CalculatorDetailScreen(
                    calculatorId = calculatorId,
                    onTitleChange = {},
                    navController = navController,
                )
            }

            composable(Screens.Bookmark.route) {
                val viewModel: BookmarkViewModel = hiltViewModel()
                BookmarkScreen(
                    viewModel,
                    navController = navController
                )
            }

            // New screens
            composable(Screens.Information.route) { InformationScreen(
                navController = navController
            ) }
            composable(Screens.UpgradeToPro.route) {
                val viewModel: SubscriptionViewModel = hiltViewModel()
                UpgradeToProScreen(
                    navController = navController,
                    viewModel = viewModel
                ) }
            composable(Screens.Settings.route) { SettingsScreen(
                navController = navController
            ) }
        }
    }
}
