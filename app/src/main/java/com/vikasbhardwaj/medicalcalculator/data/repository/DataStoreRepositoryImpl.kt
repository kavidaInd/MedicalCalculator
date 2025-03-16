package com.vikasbhardwaj.medicalcalculator.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.vikasbhardwaj.medicalcalculator.domain.repository.DataStoreRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import java.io.IOException
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("user_prefs")

class DataStoreRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : DataStoreRepository {

    private object PreferencesKey {
        val onboardingKey = booleanPreferencesKey("onboarding_completed")
        val isUserLoggedIn = booleanPreferencesKey("is_user_logged_in")
        val lastCategoryUpdate = longPreferencesKey("last_category_update")
        val lastCalculatorListUpdate = longPreferencesKey("last_calculator_list_update")
        val lastCalculatorDetailUpdate = longPreferencesKey("last_calculator_detail_update")
    }

    private val dataStore = context.dataStore

    override suspend fun saveOnboardingState(isCompleted: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKey.onboardingKey] = isCompleted
        }
    }

    override fun readOnboardingState(): Flow<Boolean> {
        return dataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences()) else throw exception
            }
            .map { preferences ->
                preferences[PreferencesKey.onboardingKey] ?: false
            }
    }

    // ✅ Save user login state
    override suspend fun saveUserLoggedInState(isLoggedIn: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKey.isUserLoggedIn] = isLoggedIn
        }
    }

    // ✅ Read user login state
    override fun isUserLoggedIn(): Flow<Boolean> {
        return dataStore.data
            .catch { exception ->
                if (exception is IOException) emit(emptyPreferences()) else throw exception
            }
            .map { preferences ->
                preferences[PreferencesKey.isUserLoggedIn] ?: false
            }
    }

    // ✅ Save last update timestamps
    override suspend fun saveLastCategoryUpdate(time: Long) {
        dataStore.edit { preferences ->
            preferences[PreferencesKey.lastCategoryUpdate] = time
        }
    }

    override suspend fun saveLastCalculatorListUpdate(time: Long) {
        dataStore.edit { preferences ->
            preferences[PreferencesKey.lastCalculatorListUpdate] = time
        }
    }

    override suspend fun saveLastCalculatorDetailUpdate(time: Long) {
        dataStore.edit { preferences ->
            preferences[PreferencesKey.lastCalculatorDetailUpdate] = time
        }
    }

    override fun getLastCategoryUpdate(): Flow<Long> = dataStore.data
        .catch { exception -> if (exception is IOException) emit(emptyPreferences()) else throw exception }
        .map { it[PreferencesKey.lastCategoryUpdate] ?: 0L }

    override fun getLastCalculatorListUpdate(): Flow<Long> = dataStore.data
        .catch { exception -> if (exception is IOException) emit(emptyPreferences()) else throw exception }
        .map { it[PreferencesKey.lastCalculatorListUpdate] ?: 0L }

    override fun getLastCalculatorDetailUpdate(): Flow<Long> = dataStore.data
        .catch { exception -> if (exception is IOException) emit(emptyPreferences()) else throw exception }
        .map { it[PreferencesKey.lastCalculatorDetailUpdate] ?: 0L }
}
