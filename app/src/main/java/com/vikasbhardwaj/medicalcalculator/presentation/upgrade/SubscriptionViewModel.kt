package com.vikasbhardwaj.medicalcalculator.presentation.upgrade

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * UI‑state holder for the “Upgrade to Pro” flow.
 */
@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val billingManager: BillingManager   // ⬅️ injected
) : ViewModel() {

    /** Hard‑code or inject your Play‑Console product id here */
    private val productId = "pro_subscription"

    /** -------------  Compose State  ------------- */
    private var _isPro by mutableStateOf(false)
    val isPro: Boolean = _isPro

    private var _isBillingReady by mutableStateOf(false)
    val isBillingReady: Boolean get() = _isBillingReady

    init {
        billingManager.setPurchaseListener {
            purchased -> _isPro = purchased
        }
    }

    /**
     * Launch Google Play purchase / subscription flow.
     * Does nothing if billing isn’t ready yet.
     */
    fun launchSubscription(activity: Activity) {
        billingManager.launchPurchaseFlow(activity, productId)
    }
}
