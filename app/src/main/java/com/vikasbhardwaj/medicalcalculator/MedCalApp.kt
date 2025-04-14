package com.vikasbhardwaj.medicalcalculator

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.HiltAndroidApp
import leakcanary.LeakCanary
import timber.log.Timber
import java.io.IOException

@HiltAndroidApp
class MedCalApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
            FirebaseCrashlytics.getInstance().isCrashlyticsCollectionEnabled = true
        } catch (e: Exception) {
            Timber.e(e, "Firebase initialization failed")
        }

        // Initialize Timber
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(CrashReportingTree())
        }

        // Initialize LeakCanary for non-release builds
        if (BuildConfig.DEBUG) {
            LeakCanary.config = LeakCanary.config.run { copy(dumpHeap = true) }
        }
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

        // Sanitize log message (if needed) before sending to Crashlytics
        val sanitizedMessage = sanitizeMessage(message)

        // Set custom Crashlytics keys
        crashlytics.setCustomKey("App_Version", BuildConfig.VERSION_NAME)
        crashlytics.setCustomKey("Device_Model", android.os.Build.MODEL)
        crashlytics.setCustomKey("OS_Version", android.os.Build.VERSION.RELEASE)
        crashlytics.log(sanitizedMessage)

        // Record exceptions
        t?.let {
            if (it is IOException) {
                Timber.e(it, "Network Error")
            } else {
                crashlytics.recordException(it)
            }
        }
    }

    /**
     * Sanitize log messages to remove sensitive information in release builds
     */
    private fun sanitizeMessage(message: String?): String {
        // Add logic to sanitize sensitive data, if needed
        return message ?: "No message"
    }
}