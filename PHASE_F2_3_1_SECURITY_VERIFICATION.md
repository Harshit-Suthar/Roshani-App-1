# Phase F2.3.1: Security & Permission Verification Document

## 1. Overview & Security Invariants

This document details the security verification of the GitHub Actions pipeline, secret isolation controls, keystore handling, and staging boundary checks implemented in `fix/phase-f2.3.1-ci-remediation`.

---

## 2. GitHub Actions Security & Permission Matrix

### A. Least-Privilege Permissions
- **Global & Job-Level Declaration**:
  ```yaml
  permissions:
    contents: read
  ```
- **Scope**: Every job in `.github/workflows/android-and-deno-ci.yml` is restricted to read-only repository contents. `GITHUB_TOKEN` cannot write code, delete branches, or create releases.

### B. Secret Isolation & Fork Protection
- **Ordinary CI Jobs**: `deno-verification`, `android-build-and-unit-tests`, and `android-instrumented-tests` do not reference or require production secrets.
- **Fork Safety**: Forked pull requests automatically receive empty secret contexts from GitHub Actions. Because ordinary CI jobs use synthetic non-production placeholder strings, fork PRs execute all verification tests cleanly without secret access.
- **Release Job Protection**: `android-release-bundle` is assigned to `environment: production-release` and triggered only on explicit release events (`workflow_dispatch`, tags `v*`, `main` branch push). It is completely inaccessible to ordinary feature branches or external PRs.

---

## 3. Keystore Handling Security Controls

1. **No Inline Command Interpolation**:
   - Secrets are passed exclusively via step-level `env:` process variables (`RELEASE_KEYSTORE_BASE64: ${{ secrets.RELEASE_KEYSTORE_BASE64 }}`). They are never echoed directly into shell command arguments (`${{ secrets... }}`).
2. **Restrictive File Permissions**:
   - Upon base64 decoding, file permissions are immediately tightened:
     `chmod 600 release.keystore`
3. **Keytool Identity Validation**:
   - Before executing Gradle, the keystore's alias and password integrity are validated using `keytool`:
     `keytool -list -keystore release.keystore -storepass "$KEYSTORE_PASSWORD" -alias "$KEY_ALIAS" > /dev/null 2>&1`
   - If `keytool` validation fails, the job immediately aborts before Gradle invocation.
4. **Mandatory Cleanup Traps**:
   - A shell exit trap (`trap 'rm -f release.keystore' EXIT`) and a dedicated post-build step (`if: always() -> rm -f release.keystore`) ensure that `release.keystore` is deleted even if the build process encounters an error or crash.
5. **No Log Exposure**:
   - `keytool` stdout/stderr is suppressed (`> /dev/null 2>&1`). Keystore contents and passwords are never printed to build logs.
6. **No Artifact Persistence**:
   - Keystore files are excluded from workflow artifact upload paths.

---

## 4. Staging Isolation Security Controls

The staging validation task (`:app:validateStagingConfig` in [`app/build.gradle.kts`](file:///D:/Android_Studio/LearnHub/app/build.gradle.kts)) enforces the following security invariants during CI runs:

- **Production Project Ref Block**: Throws `CRITICAL SAFETY BLOCK` if staging matches production project reference `kwglzrrtjukqjdwzcprn`.
- **Secret Key Block**: Throws `SECURITY BLOCK` if publishable key starts with `sb_secret_*`.
- **HTTPS Enforcement**: Requires staging URL to be a valid `https://` URL.
- **Hostname Matching**: Requires staging project reference to match the URL hostname.
- **Zero Live Access**: Operates in-memory during build configuration without connecting to live production or staging databases.
