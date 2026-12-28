package com.example.learnhub.observability

import android.content.Context
import android.content.SharedPreferences

object CrashlyticsConsentManager {

    private const val PREFS_NAME = "learnhub_privacy_prefs"
    private const val KEY_CRASHLYTICS_CONSENT = "crashlytics_opt_in_consent"

    @Volatile
    private var isInitialized = false

    @Volatile
    var isCrashlyticsEnabled: Boolean = false
        private set

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )
    }

    fun initialize(context: Context) {
        val prefs = getPrefs(context)

        isCrashlyticsEnabled = prefs.getBoolean(
            KEY_CRASHLYTICS_CONSENT,
            false
        )

        // Apply the saved preference to Firebase.
        LearnHubLogger.setCrashlyticsConsent(isCrashlyticsEnabled)

        isInitialized = true
    }

    fun setConsent(context: Context, consentGiven: Boolean) {
        getPrefs(context)
            .edit()
            .putBoolean(KEY_CRASHLYTICS_CONSENT, consentGiven)
            .apply()

        isCrashlyticsEnabled = consentGiven

        LearnHubLogger.setCrashlyticsConsent(consentGiven)
    }

    fun hasUserConsented(context: Context): Boolean {
        return getPrefs(context).getBoolean(
            KEY_CRASHLYTICS_CONSENT,
            false
        )
    }
}
