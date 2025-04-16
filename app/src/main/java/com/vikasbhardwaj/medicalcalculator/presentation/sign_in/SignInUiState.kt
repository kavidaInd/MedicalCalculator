package com.vikasbhardwaj.medicalcalculator.presentation.sign_in

data class SignInUiState(
    val isLoading: Boolean = false,
    val isGuest: Boolean = false,
    val isLoggedIn: Boolean = false,
    val errorMessage: String? = null
)