# Phase F1-C: Release Signing & Credential Hygiene Report

**Audit Branch:** `phase-f1c-audit-consolidation`  
**Base Commit (`origin/main`):** `1e7df6d5d840aa336d0c88a4ccf8f42a9e75aaf8`  
**Date:** December 18, 2026  

---

## 1. Executive Summary & Keystore Tracking Audit

A comprehensive audit of repository security, keystore files, git-ignore rules, and credential hygiene was conducted.

### 1.1 Keystore Tracking & Exposure Verification
- `release.keystore` is **NOT tracked by Git** on `origin/main` (`git ls-files release.keystore` returned empty).
- `release.keystore` exists solely as an untracked local file on disk, properly excluded from version control by `.gitignore` rules (`*.keystore`, `*.jks`).
- `keystore.properties` is untracked and excluded by `.gitignore`. No tracked files in the repository contain plaintext signing passwords.

---

## 2. Testing Keystore vs Production Signing Identity

> [!IMPORTANT]
> **KEYSTORE IDENTITY SEPARATION:**
> 1. `release.keystore` (JKS, alias `learnhub-release`) is strictly a **local developer testing and CI validation key**.
> 2. `production-release.keystore` is the permanent **production upload key** that must be generated and managed by the repository owner for Google Play Store releases.

---

## 3. Signing Certificate Fingerprints

Extracted via `keytool` from the local release keystore:

- **Key Alias:** `learnhub-release`
- **Subject / Owner:** `CN=LearnHub, OU=Engineering, O=Roshani Technologies, L=City, ST=State, C=US`
- **Signature Algorithm:** `SHA256withRSA`, 2048-bit RSA key
- **Validity:** Dec 17, 2026 to May 04, 2054
- **SHA-1 Fingerprint:** `83:65:01:C1:5F:6D:21:02:7D:BD:FA:E2:B3:91:C1:E0:72:4A:19:26`
- **SHA-256 Fingerprint:** `13:7A:8F:51:81:18:68:A9:3A:43:75:18:53:7F:23:34:EB:D1:53:86:BB:D2:F5:AE:7D:39:B7:81:AA:D7:4D:33`

---

## 4. Verification of CI Signing Fail-Closed Guard

To ensure CI fails closed rather than silently using unconfigured or testing keys when production secrets are missing:

- **Fail-Closed Build Logic:**
  `app/build.gradle.kts` evaluates `isReleaseSigningConfigured`. When keystore files or properties are missing in CI, `gradle.taskGraph.whenReady` throws an `IllegalStateException` (`RELEASE BUILD ERROR: Signing properties or keystore file missing`), causing release builds to fail closed cleanly.
- **GitHub Secrets Setup:**
  The repository owner must populate `RELEASE_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` in **GitHub Repository Settings -> Environments -> production-release** for signed release AAB builds.
