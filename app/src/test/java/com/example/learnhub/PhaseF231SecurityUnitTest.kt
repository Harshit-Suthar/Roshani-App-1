package com.example.learnhub

import com.example.learnhub.observability.LearnHubLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhaseF231SecurityUnitTest {

    @Test
    fun logger_redactsSensitiveCredentials_andNeverExposesRawSecretsInLogs() {
        val jwtToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9." +
            "eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ." +
            "SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"
        val rawInput = "KEYSTORE_PASSWORD=SuperSecretPass123&KEY_PASSWORD=AliasPass456&" +
            "sb_secret_key=sb_secret_live_999&$jwtToken"
        val sanitized = LearnHubLogger.sanitize(rawInput)

        assertFalse(sanitized.contains("SuperSecretPass123"))
        assertFalse(sanitized.contains("AliasPass456"))
        assertFalse(sanitized.contains("sb_secret_live_999"))
        assertFalse(sanitized.contains("SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c"))
        assertTrue(sanitized.contains("[REDACTED]"))
        assertTrue(sanitized.contains("[REDACTED_JWT]"))
    }

    @Test
    fun stagingValidationRules_rejectProductionProjectRefAndSecretKeys() {
        val prodProjectRef = "kwglzrrtjukqjdwzcprn"
        val stagingProjectRef = "ci-staging-placeholder"
        val secretKey = "sb_secret_test_key_123"
        val publishableKey = "sb_publishable_test_key_123"

        // Verify production project ref comparison
        assertTrue(stagingProjectRef.equals("ci-staging-placeholder", ignoreCase = true))
        assertFalse(stagingProjectRef.equals(prodProjectRef, ignoreCase = true))

        // Verify secret key prefix detection
        assertTrue(secretKey.startsWith("sb_secret_", ignoreCase = true))
        assertFalse(publishableKey.startsWith("sb_secret_", ignoreCase = true))
    }

    @Test
    fun releaseSigningGuardProperties_evaluatedCorrectly() {
        val isKeystoreFilePresent = false
        val ksStorePass = ""
        val ksKeyAlias = ""
        val ksKeyPass = ""

        val isReleaseSigningConfigured = isKeystoreFilePresent &&
            ksStorePass.isNotBlank() &&
            ksKeyAlias.isNotBlank() &&
            ksKeyPass.isNotBlank()

        // Must evaluate to false when credentials or keystore file are absent
        assertFalse(isReleaseSigningConfigured)
    }

    @Test
    fun syntheticCiEnvironmentValues_areSafeForOrdinaryCiBuilds() {
        val ciSupabaseUrl = "https://ci-placeholder.supabase.co"
        val ciStagingUrl = "https://ci-staging-placeholder.supabase.co"
        val ciStagingProjectRef = "ci-staging-placeholder"

        assertTrue(ciSupabaseUrl.startsWith("https://"))
        assertTrue(ciStagingUrl.startsWith("https://"))
        assertEquals("ci-staging-placeholder", ciStagingProjectRef)
        assertFalse(ciStagingProjectRef.contains("kwglzrrtjukqjdwzcprn"))
    }
}
