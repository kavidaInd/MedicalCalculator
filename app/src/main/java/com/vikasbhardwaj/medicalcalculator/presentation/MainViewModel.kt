package com.vikasbhardwaj.medicalcalculator.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.domain.repository.AuthRepository
import com.vikasbhardwaj.medicalcalculator.domain.repository.DataStoreRepository
import com.vikasbhardwaj.medicalcalculator.presentation.navigation.Screens
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val dataStoreRepository: DataStoreRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _startDestination = MutableStateFlow(Screens.SignIn.route) // ✅ Flow for UI updates
    val startDestination = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val isOnboardingCompleted = dataStoreRepository.readOnboardingState().first()
            val isUserLoggedIn = dataStoreRepository.isUserLoggedIn().first() // ✅ Fetch login state from DataStore

            _startDestination.value = when {
                !isOnboardingCompleted -> Screens.Welcome.route
                isUserLoggedIn -> Screens.Categories.route
                else -> Screens.SignIn.route
            }
        }
    }
}
