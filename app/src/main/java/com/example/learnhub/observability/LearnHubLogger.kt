
package com.example.learnhub.observability

import android.util.Log
import com.example.learnhub.BuildConfig
import com.google.firebase.crashlytics.FirebaseCrashlytics

interface CrashReporter {
    fun recordException(throwable: Throwable)
    fun log(message: String)
    fun setCollectionEnabled(enabled: Boolean)
}

class FirebaseCrashReporter : CrashReporter {

    @Volatile
    private var collectionEnabled = false

    override fun recordException(throwable: Throwable) {
        if (!collectionEnabled) return

        // Do not send the original Throwable because its message or cause
        // may contain sensitive information.
        val safeMessage = LearnHubLogger.sanitize(
            throwable.message.orEmpty()
        )
        val safeException = RuntimeException(
            "Reported exception (${throwable.javaClass.simpleName}): $safeMessage"
        )

        runCatching {
            FirebaseCrashlytics.getInstance().recordException(safeException)
        }.onFailure {
            Log.w("LearnHub", "Could not record Crashlytics exception")
        }
    }

    override fun log(message: String) {
        if (!collectionEnabled) return

        val sanitized = LearnHubLogger.sanitize(message)

        runCatching {
            FirebaseCrashlytics.getInstance().log(sanitized)
        }.onFailure {
            Log.w("LearnHub", "Could not send Crashlytics log")
        }
    }

    override fun setCollectionEnabled(enabled: Boolean) {

        // Fail closed immediately for manually submitted reports.
        if (!enabled) {
            collectionEnabled = false
        }

        runCatching {
            val crashlytics = FirebaseCrashlytics.getInstance()

            crashlytics.setCrashlyticsCollectionEnabled(enabled)

            // Delete locally cached reports when consent is withdrawn.
            // This is attempted again during the next application startup.
            if (!enabled) {
                crashlytics.deleteUnsentReports()
            }
        }.onSuccess {
            collectionEnabled = enabled
        }.onFailure {
            collectionEnabled = false
            Log.w(
                "LearnHub",
                "Could not update Crashlytics collection setting"
            )
        }
    }
}

object LearnHubLogger {

    private const val DEFAULT_TAG = "LearnHub"

    @Volatile
    var isDebugMode: Boolean =
        BuildConfig.DEBUG || BuildConfig.APP_ENV != "production"

    var crashReporter: CrashReporter = FirebaseCrashReporter()

    fun d(tag: String = DEFAULT_TAG, message: String) {
        if (isDebugMode) {
            runCatching { Log.d(tag, sanitize(message)) }
        }
    }

    fun i(tag: String = DEFAULT_TAG, message: String) {
        if (isDebugMode) {
            runCatching { Log.i(tag, sanitize(message)) }
        }
    }

    fun w(
        tag: String = DEFAULT_TAG,
        message: String,
        throwable: Throwable? = null
    ) {
        val cleanMessage = sanitize(message)

        val safeMessage = if (throwable != null) {
            "$cleanMessage (exception: ${throwable.javaClass.simpleName})"
        } else {
            cleanMessage
        }

        runCatching {
            Log.w(tag, safeMessage)
        }
    }

    fun e(
        tag: String = DEFAULT_TAG,
        message: String,
        throwable: Throwable? = null
    ) {
        val cleanMessage = sanitize(message)

        runCatching {
            Log.e(tag, cleanMessage)
        }

        reportNonFatal(cleanMessage, throwable)
    }

    fun reportNonFatal(
        message: String,
        throwable: Throwable? = null
    ) {
        val cleanMessage = sanitize(message)

        if (isDebugMode) {
            runCatching {
                Log.d(
                    DEFAULT_TAG,
                    "[Observability Non-Fatal]: $cleanMessage"
                )
            }
        }

        crashReporter.log(cleanMessage)

        if (throwable != null) {
            crashReporter.recordException(throwable)
        }
    }

    fun setCrashlyticsConsent(consentGiven: Boolean) {
        crashReporter.setCollectionEnabled(consentGiven)

        i(
            "Observability",
            "Crashlytics consent setting updated"
        )
    }

    fun sanitize(raw: String): String {
        return raw
            .replace(
                Regex("(?i)bearer\\s+[A-Za-z0-9._-]+"),
                "Bearer [REDACTED]"
            )
            .replace(
                Regex("(?i)password=([^&\\s]+)"),
                "password=[REDACTED]"
            )
            .replace(
                Regex("(?i)access_token=([^&\\s]+)"),
                "access_token=[REDACTED]"
            )
            .replace(
                Regex("(?i)sb_secret_[A-Za-z0-9_-]+"),
                "sb_secret_[REDACTED]"
            )
    }
}
