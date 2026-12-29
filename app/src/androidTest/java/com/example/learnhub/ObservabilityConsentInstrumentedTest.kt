package com.example.learnhub

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.learnhub.observability.CrashReporter
import com.example.learnhub.observability.CrashlyticsConsentManager
import com.example.learnhub.observability.LearnHubLogger
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ObservabilityConsentInstrumentedTest {

    private lateinit var context: Context
    private lateinit var originalReporter: CrashReporter
    private lateinit var fakeReporter: FakeCrashReporter

    private val prefsName = "learnhub_privacy_prefs"

    private class FakeCrashReporter : CrashReporter {
        var collectionEnabled: Boolean? = null
        val loggedMessages = mutableListOf<String>()
        val recordedExceptions = mutableListOf<Throwable>()

        override fun recordException(throwable: Throwable) {
            recordedExceptions.add(throwable)
        }

        override fun log(message: String) {
            loggedMessages.add(message)
        }

        override fun setCollectionEnabled(enabled: Boolean) {
            collectionEnabled = enabled
        }
    }

    @Before
    fun setUp() {
        val applicationContext =
            ApplicationProvider.getApplicationContext<Context>()

        context = object : ContextWrapper(applicationContext) {
            override fun getSharedPreferences(
                name: String,
                mode: Int
            ): SharedPreferences {
                return applicationContext.getSharedPreferences(
                    "test_$name",
                    mode
                )
            }
        }

        context.getSharedPreferences(
            prefsName,
            Context.MODE_PRIVATE
        ).edit().clear().commit()

        originalReporter = LearnHubLogger.crashReporter
        fakeReporter = FakeCrashReporter()
        LearnHubLogger.crashReporter = fakeReporter
    }

    @After
    fun tearDown() {
        context.getSharedPreferences(
            prefsName,
            Context.MODE_PRIVATE
        ).edit().clear().commit()

        LearnHubLogger.crashReporter = originalReporter
    }

    @Test
    fun crashlyticsConsent_defaultsToDisabled() {
        CrashlyticsConsentManager.initialize(context)

        assertFalse(CrashlyticsConsentManager.isCrashlyticsEnabled)
        assertFalse(CrashlyticsConsentManager.hasUserConsented(context))
        assertEquals(false, fakeReporter.collectionEnabled)
    }

    @Test
    fun crashlyticsConsent_persistsAndRestoresUserPreference() {
        CrashlyticsConsentManager.initialize(context)

        CrashlyticsConsentManager.setConsent(context, true)

        assertTrue(CrashlyticsConsentManager.isCrashlyticsEnabled)
        assertTrue(CrashlyticsConsentManager.hasUserConsented(context))
        assertEquals(true, fakeReporter.collectionEnabled)

        // Simulate a fresh initialization using the persisted preference.
        fakeReporter.collectionEnabled = null
        CrashlyticsConsentManager.initialize(context)

        assertTrue(CrashlyticsConsentManager.isCrashlyticsEnabled)
        assertEquals(true, fakeReporter.collectionEnabled)

        // Withdraw consent.
        CrashlyticsConsentManager.setConsent(context, false)

        assertFalse(CrashlyticsConsentManager.isCrashlyticsEnabled)
        assertFalse(CrashlyticsConsentManager.hasUserConsented(context))
        assertEquals(false, fakeReporter.collectionEnabled)
    }

    @Test
    fun logger_delegatesReportsToConfiguredCrashReporter() {
        val message = "Test observability event"

        val exception = IllegalStateException("Test exception")

        LearnHubLogger.reportNonFatal(message, exception)

        assertEquals(
            listOf(message),
            fakeReporter.loggedMessages
        )

        assertEquals(1, fakeReporter.recordedExceptions.size)
        assertEquals(exception, fakeReporter.recordedExceptions.first())
    }
}
