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
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.vikasbhardwaj.medicalcalculator.presentation.navigation.RootNavHost
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.NewsShoTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupSplashScreen()
        enableEdgeToEdge()

        setContent {
            NewsShoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val startDestination by viewModel.startDestination.collectAsState() // ✅ Observe changes properly

                    RootNavHost(navController = navController, startDestination = startDestination)
                }
            }
        }
    }

    private fun setupSplashScreen() {
        var keepSplashScreenOn = true

        installSplashScreen().setKeepOnScreenCondition { keepSplashScreenOn }

        lifecycleScope.launch {
            delay(1000)
            keepSplashScreenOn = false
        }
    }
}
