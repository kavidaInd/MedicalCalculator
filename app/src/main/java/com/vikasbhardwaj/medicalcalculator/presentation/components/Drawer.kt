package com.vikasbhardwaj.medicalcalculator.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vikasbhardwaj.medicalcalculator.presentation.navigation.Screens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarWithMenu(scope: CoroutineScope, drawerState: DrawerState) {
    TopAppBar(
        title = {
            Text(
                "MedCalc Medical Calculator",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        navigationIcon = {
            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                Icon(Icons.Default.Menu, contentDescription = "Menu")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
fun DrawerContent(
    scope: CoroutineScope,
    drawerState: DrawerState,
    onDrawerItemClicked: (String) -> Unit,
    currentRoute: String?
) {
    val drawerWidth = (LocalConfiguration.current.screenWidthDp.dp * 3) / 4
    val drawerScreens = listOf(
        Screens.Bookmark,
        Screens.Account,
        Screens.Information,
//        Screens.Settings,
        Screens.UpgradeToPro
    )

    ModalDrawerSheet(modifier = Modifier.width(drawerWidth)) {
        Column {
            DrawerHeader()
            HorizontalDivider()
            drawerScreens.forEach { screen ->
                DrawerMenuItem(screen, currentRoute, onDrawerItemClicked, drawerState, scope)
            }
        }
    }
}

@Composable
fun DrawerHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(20.dp)
    ) {
        Text(
            "Options",
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.headlineSmall
        )
    }
}

@Composable
fun DrawerMenuItem(
    screen: Screens,
    currentRoute: String?,
    onDrawerItemClicked: (String) -> Unit,
    drawerState: DrawerState,
    scope: CoroutineScope
) {
    NavigationDrawerItem(
        label = { Text(stringResource(screen.label)) },
        selected = screen.route == currentRoute,
        onClick = {
            scope.launch { drawerState.close() }
            onDrawerItemClicked(screen.route)
        },
        icon = {
            Icon(
                painter = painterResource(screen.icon),
                contentDescription = stringResource(screen.label)
            )
        }
    )
}