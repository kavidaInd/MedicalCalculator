package com.vikasbhardwaj.medicalcalculator.presentation.upgrade

import android.app.Activity
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.vikasbhardwaj.medicalcalculator.presentation.components.ScreenWithDrawer
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme

/**
 * “Upgrade to Pro” UI only.
 * – One headline, a short description, an **Upgrade Now** button, and a “Maybe Later” text‑button.
 * – Button is disabled (and copy changes) when the user already owns the subscription.
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun UpgradeToProScreen(
    navController: NavHostController,
    viewModel: SubscriptionViewModel          // pass from parent or obtain via hiltViewModel()
) {
    val ctx      = LocalContext.current
    val activity = remember(ctx) { ctx as? Activity }
    val isPro = viewModel.isPro

    /** host layout with a drawer + top bar (your helper) */
    ScreenWithDrawer(
        navController    = navController,
        screenTitle      = "Upgrade to Pro",
        currentRoute     = "upgrade_to_pro_screen",
        showBackButton   = true
    ) { padding ->
        MedCalTheme {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement  = Arrangement.Top
            ) {

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Upgrade to MedCalc Pro and get unlimited access to premium medical calculators designed for advanced clinical use. Enjoy an ad-free experience and priority support to help you work faster and smarter.",
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(Modifier.height(32.dp))

                /** -------- Upgrade button -------- */
                Button(
                    onClick  = { activity?.let { viewModel.launchSubscription(it) } },
                    enabled  = !isPro,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isPro) "You’re Pro 🎉" else "Upgrade Now")
                }

                Spacer(Modifier.height(16.dp))

                TextButton(onClick = { navController.popBackStack() }) {
                    Text("Maybe Later")
                }
            }
        }
    }
}
