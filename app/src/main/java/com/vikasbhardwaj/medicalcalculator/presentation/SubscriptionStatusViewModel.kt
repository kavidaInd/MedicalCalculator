package com.vikasbhardwaj.medicalcalculator.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.presentation.upgrade.BillingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionStatusViewModel @Inject constructor(
    private val billingManager: BillingManager
) : ViewModel() {

    private val _isPro = MutableStateFlow(false)
    val isPro: StateFlow<Boolean> = _isPro

    init {
        checkSubscriptionStatus()
    }

    private fun checkSubscriptionStatus() {
        viewModelScope.launch {
            billingManager.setPurchaseListener { purchased ->
                _isPro.value = purchased
            }
            billingManager.checkExistingPurchase()
        }
    }
}
