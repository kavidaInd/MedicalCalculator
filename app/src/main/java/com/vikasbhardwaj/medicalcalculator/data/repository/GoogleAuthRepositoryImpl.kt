package com.vikasbhardwaj.medicalcalculator.data.repository

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.vikasbhardwaj.medicalcalculator.R
import com.vikasbhardwaj.medicalcalculator.domain.model.SignInResult
import com.vikasbhardwaj.medicalcalculator.domain.model.UserData
import com.vikasbhardwaj.medicalcalculator.domain.repository.AuthRepository
import com.vikasbhardwaj.medicalcalculator.domain.repository.DataStoreRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import timber.log.Timber
import javax.inject.Inject

private const val TAG = "GoogleAuthRepositoryImpl"

class GoogleAuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val auth: FirebaseAuth,
    private val credentialManager: CredentialManager,
    private val dataStoreRepository: DataStoreRepository
) : AuthRepository {

    override suspend fun getGoogleToken(activityContext: Context): String? {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(context.getString(R.string.web_client_id))
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()

        return try {
            Timber.d("Fetching Google token...")
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            Timber.d("Google ID token retrieved successfully.")
            googleIdTokenCredential.idToken
        } catch (e: GetCredentialException) {
            Timber.e("Google Credential Exception: ${e.message}, Type: ${e.type}")
            null
        } catch (e: GoogleIdTokenParsingException) {
            Timber.e("Invalid Google ID token: ${e.message}")
            null
        }
    }

    override suspend fun signIn(token: String): SignInResult {
        return try {
            Timber.d("Signing in with Google token...")
            val authCredential = GoogleAuthProvider.getCredential(token, null)
            val user = auth.signInWithCredential(authCredential).await().user

            if (user != null) {
                Timber.d( "User signed in successfully: ${user.uid}")
                dataStoreRepository.saveUserLoggedInState(true) // ✅ Save login state

                SignInResult(
                    userData = user.toUserData(),
                    error = null
                )
            } else {
                Timber.e( "Sign-in failed: User data is null.")
                SignInResult(userData = null, error = "Sign-in failed")
            }
        } catch (e: Exception) {
            Timber.e( "Sign-in error: ${e.message}")
            SignInResult(userData = null, error = e.message)
        }
    }

    override suspend fun signUp(token: String): SignInResult {
        return try {
            Timber.d("Signing up new user...")
            val authCredential = GoogleAuthProvider.getCredential(token, null)
            val user = auth.signInWithCredential(authCredential).await().user

            if (user != null) {
                Timber.d( "User signed up successfully: ${user.uid}")
                dataStoreRepository.saveUserLoggedInState(true) // ✅ Save login state

                SignInResult(
                    userData = user.toUserData(),
                    error = null
                )
            } else {
                Timber.e("Sign-up failed: User data is null.")
                SignInResult(userData = null, error = "Sign-up failed")
            }
        } catch (e: Exception) {
            Timber.e("Sign-up error: ${e.message}")
            SignInResult(userData = null, error = e.message)
        }
    }

    override fun getUserData(): UserData? {
        return auth.currentUser?.toUserData()
    }

    override suspend fun logout() {
        try {
            auth.signOut()
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
            dataStoreRepository.saveUserLoggedInState(false) // ✅ Clear login state
            Timber.d( "User logged out successfully.")
        } catch (e: Exception) {
            Timber.e("Logout error: ${e.message}")
        }
    }

    override suspend fun deleteAccount() {
        try {
            auth.currentUser?.delete()?.await()
            dataStoreRepository.saveUserLoggedInState(false) // ✅ Clear login state
            Timber.d("Account deleted successfully.")
        } catch (e: Exception) {
            Timber.e("Delete account error: ${e.message}")
        }
    }

    /**
     * Extension function to convert FirebaseUser to UserData
     */
    private fun com.google.firebase.auth.FirebaseUser.toUserData(): UserData {
        return UserData(
            id = uid,
            name = displayName,
            imageUrl = photoUrl?.toString()
        )
    }

    override suspend fun signInAnonymously(): SignInResult {
        return try {
            val result = auth.signInAnonymously().await()
            SignInResult(
                userData = result.user?.let { user ->
                    UserData(
                        id = user.uid,
                        name = "Guest",
                        imageUrl = null
                    )
                },
                error = null
            )
        } catch (e: Exception) {
            SignInResult(userData = null, error = e.message)
        }
    }
}
