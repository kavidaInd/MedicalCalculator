package com.vikasbhardwaj.medicalcalculator.presentation.account

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vikasbhardwaj.medicalcalculator.R
import com.vikasbhardwaj.medicalcalculator.domain.model.UserData
import com.vikasbhardwaj.medicalcalculator.presentation.account.components.AccountImage
import com.vikasbhardwaj.medicalcalculator.presentation.account.components.LogOutAndDeleteAccountButtons
import com.vikasbhardwaj.medicalcalculator.presentation.components.ConfirmationDialog
import com.vikasbhardwaj.medicalcalculator.presentation.components.LoadingContent
import com.vikasbhardwaj.medicalcalculator.presentation.ui.theme.MedCalTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    navController: NavController,
    userData: UserData?,
    isLoading: Boolean,
    showDialog: Boolean,
    onLogOutClicked: () -> Unit,
    onDeleteAccountClicked: () -> Unit,
    changeShowDialogValue: (Boolean) -> Unit
) {
    MedCalTheme {
        Scaffold(
            topBar = {
                // Title Bar with Back Button
                TopAppBar(
                    title = { Text(stringResource(R.string.account)) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isLoading) {
                    LoadingContent(modifier = Modifier.align(Alignment.Center))
                } else {
                    AccountBody(
                        userData = userData,
                        onLogOutClicked = onLogOutClicked,
                        onDeleteAccountClicked = { changeShowDialogValue(true) }
                    )
                }
            }
            if (showDialog) {
                ConfirmationDialog(
                    titleText = R.string.delete_account_alert_dialog_title,
                    descriptionText = R.string.delete_account_alert_dialog_text,
                    onDismissRequest = { changeShowDialogValue(false) },
                    onCancelClicked = { changeShowDialogValue(false) },
                    onConfirmClicked = {
                        onDeleteAccountClicked()
                        changeShowDialogValue(false)
                    }
                )
            }
        }
    }
}

@Composable
fun AccountBody(
    userData: UserData?,
    onLogOutClicked: () -> Unit,
    onDeleteAccountClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AccountImage(
            url = userData?.imageUrl
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = userData?.name ?: stringResource(R.string.no_name),
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(16.dp))
        LogOutAndDeleteAccountButtons(
            onLogOutClicked = onLogOutClicked,
            onDeleteAccountClicked = onDeleteAccountClicked
        )
    }
}

@Preview(showBackground = true, apiLevel = 33)
@Composable
fun AccountScreenPreview() {
    MedCalTheme {
        AccountScreen(
            navController = NavController(context = LocalContext.current),
            userData = UserData(
                id = "1",
                imageUrl = "",
                name = "xyz"
            ),
            isLoading = false,
            showDialog = false,
            onLogOutClicked = {},
            onDeleteAccountClicked = {},
            changeShowDialogValue = {}
        )
    }
}
