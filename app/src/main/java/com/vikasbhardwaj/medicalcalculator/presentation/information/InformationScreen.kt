package com.vikasbhardwaj.medicalcalculator.presentation.information

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme
import dev.jeziellago.compose.markdowntext.MarkdownText
import androidx.navigation.NavHostController
import com.vikasbhardwaj.medicalcalculator.presentation.components.ScreenWithDrawer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun InformationScreen(navController: NavHostController) {
    ScreenWithDrawer(
        navController = navController,
        screenTitle = "App Information",
        currentRoute = "information_screen",
        showBackButton = true,
        content = { paddingValues ->
            MedCalTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()), // 👈 Enable vertical scrolling
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "App Information",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    MarkdownText(
                        markdown = """
                            # App Overview
                            Welcome to MedCalc, a medical calculator app to help professionals make precise calculations with ease.

                            ## Features:
                            - Accurate medical formulas
                            - Easy to use interface
                            - Offline support

                            ## More Information
                            Find out more on our website or contact support for help.
                        """.trimIndent()
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Developer Information",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    MarkdownText(
                        markdown = """
                            ## About the Developer
                            MedCalc was developed by **Vikas Bhardwaj**, an experienced software developer with a passion for building tools that help professionals in the healthcare industry.
                            
                            ## Contact Information:
                            - Email: vikas.bhardwaj@example.com
                            - Website: [www.vikasbhardwaj.in](http://www.vikasbhardwaj.in)
                            - Developer Profile: RDKV
                        """.trimIndent()
                    )
                }
            }
        }
    )
}
