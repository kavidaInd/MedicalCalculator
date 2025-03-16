package com.vikasbhardwaj.medicalcalculator.presentation.account

import com.vikasbhardwaj.medicalcalculator.domain.model.UserData

data class AccountUiState(
    val userData: UserData? = null,
    val isLoading: Boolean = false,
    val showDialog: Boolean = false,
    val isUserDeleted: Boolean = false
)