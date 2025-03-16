package com.vikasbhardwaj.medicalcalculator.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    // ✅ Create a single MutableStateFlow for UI State
    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    init {
        getUserData()
    }

    private fun getUserData() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        authRepository.getUserData().apply {
            _uiState.value = _uiState.value.copy(userData = this, isLoading = false)
        }
    }

    fun logOut() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            authRepository.deleteAccount()
            authRepository.logout()
            _uiState.value = _uiState.value.copy(isUserDeleted = true)
        }
    }

    fun changeShowDialogValue(value: Boolean) {
        _uiState.value = _uiState.value.copy(showDialog = value)
    }
}
