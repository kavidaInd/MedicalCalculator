package com.vikasbhardwaj.medicalcalculator.presentation

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.vikasbhardwaj.medicalcalculator.presentation.navigation.RootNavHost
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Install splash screen
        var keepSplashScreenOn by mutableStateOf(true)
        installSplashScreen().setKeepOnScreenCondition { keepSplashScreenOn }

        enableEdgeToEdge()

        setContent {
            MedCalTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = dynamicGradientBrush(isSystemInDarkTheme())
                        ),
                    color = Color.Transparent
                ) {
                    val navController = rememberNavController()
                    val startDestination by viewModel.startDestination.collectAsState()

                    // Dismiss splash screen once the startDestination is ready
                    LaunchedEffect(startDestination) {
                        if (startDestination.isNotEmpty()) {
                            keepSplashScreenOn = false
                        }
                    }

                    // Navigate using the correct startDestination
                    if (startDestination.isNotEmpty()) {
                        RootNavHost(
                            navController = navController,
                            startDestination = startDestination
                        )
                    } else {
                        // Fallback: Show a loading or placeholder screen
                        LoadingScreen()
                    }
                }
            }
        }
    }
}

/**
 * Function to provide dynamic gradient brush for light/dark theme
 */
@Composable
fun dynamicGradientBrush(isDarkTheme: Boolean): Brush {
    return if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E293B), // Dark blue
                Color(0xFF273449)  // Darker blue
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF2F6FC), // Light soft blue
                Color(0xFFE8EEF8)  // Light soft white-blue
            )
        )
    }
}

/**
 * A composable to display a fallback loading screen while the app initializes.
 */
@Composable
fun LoadingScreen() {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Loading...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}