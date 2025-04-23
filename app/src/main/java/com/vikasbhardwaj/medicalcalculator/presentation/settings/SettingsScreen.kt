package com.vikasbhardwaj.medicalcalculator.presentation.settings

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme
import androidx.navigation.NavHostController
import com.vikasbhardwaj.medicalcalculator.presentation.components.ScreenWithDrawer

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SettingsScreen(navController: NavHostController, settingsViewModel: SettingsViewModel = hiltViewModel()) {
    val isDarkTheme by settingsViewModel.isDarkTheme.observeAsState(initial = false)
    val notificationsEnabled by settingsViewModel.notificationsEnabled.observeAsState(initial = true)

    // Use ScreenWithDrawer for the screen layout
    ScreenWithDrawer(
        navController = navController,
        screenTitle = "Settings",
        currentRoute = "settings_screen",  // Or the appropriate route name
        showBackButton = true,
        content = { paddingValues ->
            MedCalTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Theme Setting
                    SettingOption(
                        label = "Theme",
                        currentValue = if (isDarkTheme) "Dark" else "Light",
                        onClick = {
                            settingsViewModel.toggleTheme() // Toggle theme
                        }
                    )

                    // Notifications Setting
                    SettingOption(
                        label = "Notifications",
                        currentValue = if (notificationsEnabled) "Enabled" else "Disabled",
                        onClick = {
                            settingsViewModel.toggleNotifications() // Toggle notifications
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Save Settings Button
                    Button(
                        onClick = {
                            // The settings are automatically saved via the ViewModel's toggle functions
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Settings")
                    }
                }
            }
        }
    )
}

@Composable
fun SettingOption(label: String, currentValue: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        TextButton(onClick = onClick) {
            Text(text = currentValue)
        }
    }
}
