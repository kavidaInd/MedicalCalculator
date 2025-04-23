package com.vikasbhardwaj.medicalcalculator.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.LiveData
import com.vikasbhardwaj.medicalcalculator.presentation.util.PreferenceUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _isDarkTheme = MutableLiveData<Boolean>()
    val isDarkTheme: LiveData<Boolean> get() = _isDarkTheme

    private val _notificationsEnabled = MutableLiveData<Boolean>()
    val notificationsEnabled: LiveData<Boolean> get() = _notificationsEnabled

    init {
        loadSettings()
    }

    private fun loadSettings() {
        // Load the theme and notification settings from SharedPreferences or DataStore
        viewModelScope.launch {
            _isDarkTheme.value = PreferenceUtils.isDarkTheme(context)
            _notificationsEnabled.value = PreferenceUtils.areNotificationsEnabled(context)
        }
    }

    fun toggleTheme() {
        val newTheme = !(_isDarkTheme.value ?: false)
        _isDarkTheme.value = newTheme

        // Make sure to launch the suspend function within a coroutine
        viewModelScope.launch {
            PreferenceUtils.saveDarkTheme(context, newTheme)
        }
    }

    fun toggleNotifications() {
        val newNotificationSetting = !(_notificationsEnabled.value ?: true)
        _notificationsEnabled.value = newNotificationSetting
        viewModelScope.launch {
            PreferenceUtils.saveNotificationsEnabled(context, newNotificationSetting)
        }
    }
}
