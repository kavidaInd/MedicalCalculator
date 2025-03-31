package com.vikasbhardwaj.medicalcalculator.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.vikasbhardwaj.medicalcalculator.presentation.navigation.RootNavHost
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.NewsShoTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var keepSplashScreenOn = true

        // Install splash screen and hold it until startDestination is ready
        installSplashScreen().setKeepOnScreenCondition { keepSplashScreenOn }

        enableEdgeToEdge()

        setContent {
            NewsShoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val startDestination by viewModel.startDestination.collectAsState()

                    // Dismiss splash screen once startDestination is ready
                    LaunchedEffect(startDestination) {
                        if (startDestination.isNotEmpty()) {
                            keepSplashScreenOn = false
                        }
                    }

                    // Navigate using the correct startDestination
                    if (startDestination.isNotEmpty()) {
                        RootNavHost(navController = navController, startDestination = startDestination)
                    }
                }
            }
        }
    }
}
