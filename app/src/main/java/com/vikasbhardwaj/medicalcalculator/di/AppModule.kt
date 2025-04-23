package com.vikasbhardwaj.medicalcalculator.di

import android.content.Context
import androidx.credentials.CredentialManager
import com.android.billingclient.api.BillingClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.vikasbhardwaj.medicalcalculator.presentation.upgrade.BillingManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideCredentialManager(
        @ApplicationContext context: Context
    ): CredentialManager {
        return CredentialManager.create(context)
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    /* ------------- Play Billing ------------- */

    /**
     * A single BillingClient that lives as long as the app process.
     * We keep it here so that [BillingManager] can receive an already‑connected
     * client if you prefer, but you can also let BillingManager build its own.
     */
    @Provides @Singleton
    fun provideBillingClient(
        @ApplicationContext context: Context
    ): BillingClient =
        BillingClient.newBuilder(context)
            .enablePendingPurchases()       // required
            .setListener { _, _ -> /* global fallback – usually no‑op */ }
            .build()

    /**
     * BillingManager wrapper that exposes the purchase callback to whoever injects it.
     * Replace the empty lambda with a helper class if you need to forward the callback
     * to multiple places (e.g. a global `ProStatusRepository`).
     */
    @Provides @Singleton
    fun provideBillingManager(
        @ApplicationContext context: Context,
        billingClient: BillingClient        // the singleton above
    ): BillingManager = BillingManager(
        context = context,
        onPurchaseUpdated = {},
        externalClient = billingClient
    )
}