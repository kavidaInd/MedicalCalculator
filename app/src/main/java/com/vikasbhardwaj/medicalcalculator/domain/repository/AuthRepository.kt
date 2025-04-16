package com.vikasbhardwaj.medicalcalculator.domain.repository

import android.content.Context
import com.vikasbhardwaj.medicalcalculator.domain.model.SignInResult
import com.vikasbhardwaj.medicalcalculator.domain.model.UserData

interface AuthRepository {

    /**
     * Retrieves Google authentication token.
     * @param activityContext The context of the current activity.
     * @return The authentication token or null if retrieval fails.
     */
    suspend fun getGoogleToken(activityContext: Context): String?

    /**
     * Signs in a user with the given authentication token.
     * @param token Google authentication token.
     * @return Sign-in result containing user data or an error.
     */
    suspend fun signIn(token: String): SignInResult

    /**
     * Signs up a new user if not already registered.
     * @param token Google authentication token.
     * @return Sign-in result after successful registration.
     */
    suspend fun signUp(token: String): SignInResult

    /**
     * Retrieves currently signed-in user data.
     * @return User data if signed in, otherwise null.
     */
    fun getUserData(): UserData?

    /**
     * Logs out the currently signed-in user.
     */
    suspend fun logout()

    /**
     * Deletes the current user's account.
     */
    suspend fun deleteAccount()

    suspend fun signInAnonymously(): SignInResult

}
