package com.vikasbhardwaj.medicalcalculator.domain.repository

import kotlinx.coroutines.flow.Flow

interface DataStoreRepository {

    suspend fun saveOnboardingState(isCompleted: Boolean)

    fun readOnboardingState(): Flow<Boolean>

    suspend fun saveUserLoggedInState(isLoggedIn: Boolean)

    fun isUserLoggedIn(): Flow<Boolean>

    fun getLastCategoryUpdate(): Flow<Long>

    fun getLastCalculatorListUpdate(): Flow<Long>

    fun getLastCalculatorDetailUpdate() : Flow<Long>

    suspend fun saveLastCategoryUpdate(time: Long)

    suspend fun saveLastCalculatorListUpdate(time: Long)

    suspend fun saveLastCalculatorDetailUpdate(time: Long)
}
