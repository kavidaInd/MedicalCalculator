package com.vikasbhardwaj.medicalcalculator.presentation.sign_in

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.domain.model.SignInResult
import com.vikasbhardwaj.medicalcalculator.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState = _uiState.asStateFlow()

    private fun updateUiState(result: SignInResult) {
        _uiState.update { state ->
            state.copy(
                isLoggedIn = result.userData != null,
                isGuest = false,
                errorMessage = result.error,
                isLoading = false
            )
        }
    }

    fun signInAsGuest() {
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                isGuest = true,
                errorMessage = null,
                isLoading = false
            )
        }
    }

    fun getSignedInUser() = authRepository.getUserData()

    fun signInWithGoogle(activityContext: Context) {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val tokenResult = authRepository.getGoogleToken(activityContext)

            if (tokenResult != null) {
                val signInResult = authRepository.signIn(tokenResult)

                if (signInResult.userData == null) {
                    // If user does not exist, attempt sign-up
                    val signUpResult = authRepository.signUp(tokenResult)
                    updateUiState(signUpResult)
                } else {
                    updateUiState(signInResult)
                }
            } else {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Google sign-in failed") }
            }
        }
    }

    fun resetState() = _uiState.update { SignInUiState() }
}
