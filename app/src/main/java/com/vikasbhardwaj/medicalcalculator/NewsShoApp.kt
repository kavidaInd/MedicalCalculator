package com.vikasbhardwaj.medicalcalculator

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp
import leakcanary.LeakCanary
import timber.log.Timber
import java.io.IOException

@HiltAndroidApp
class NewsShoApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true

        // Initialize Timber
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(CrashReportingTree())
        }

        LeakCanary.config = LeakCanary.config.run { copy(dumpHeap = true) }

    }
}

/**
 * Custom Timber Tree for Firebase Crashlytics in Release Builds
 */
class CrashReportingTree : Timber.Tree() {
    private val crashlytics = FirebaseCrashlytics.getInstance()

    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        if (priority == android.util.Log.VERBOSE || priority == android.util.Log.DEBUG) {
            return
        }

        // Send logs to Firebase Crashlytics
        crashlytics.setCustomKey("App_Version", BuildConfig.VERSION_NAME)
        crashlytics.setCustomKey("Device_Model", android.os.Build.MODEL)
        crashlytics.setCustomKey("OS_Version", android.os.Build.VERSION.RELEASE)
        crashlytics.log(message)
        t?.let {
            if (it is IOException) {
                Timber.e(it, "Network Error")
            } else {
                crashlytics.recordException(it)
            }
        }
    }
}