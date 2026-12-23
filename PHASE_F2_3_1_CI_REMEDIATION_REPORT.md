# Phase F2.3.1: GitHub Actions CI Remediation & Release Secret Isolation Report

## 1. Executive Summary

Phase F2.3.1 resolves the GitHub Actions workflow execution failure identified in Phase F2.3 and implements a hardened, secure CI pipeline ([`.github/workflows/android-and-deno-ci.yml`](file:///D:/Android_Studio/LearnHub/.github/workflows/android-and-deno-ci.yml)) on branch `fix/phase-f2.3.1-ci-remediation`.

The remediation establishes an uncompromised two-tier pipeline architecture:
1. **Ordinary PR / Feature CI**: Executes complete verification (Deno type checks/tests, KtLint, Detekt, JVM unit tests, OWASP audit, Android Lint, Staging validation & build, Debug build, and Emulator instrumented tests) with **zero access to release signing secrets or production credentials**.
2. **Protected Release Verification**: Restricts signed release AAB generation to explicit release triggers (`workflow_dispatch`, version tags `v*`, or `main` pushes) using a protected GitHub Environment (`production-release`), hardened keystore decoding, `keytool` validation, and mandatory cleanup traps.

---

## 2. Root Cause Analysis of Previous Workflow Failure

### Primary Failure Cause
In Phase F2.3, `.github/workflows/android-and-deno-ci.yml` contained a direct reference to the `secrets` context inside a job-level `if` conditional expression:
```yaml
# INVALID SYNTAX (Phase F2.3):
jobs:
  android-release-bundle:
    if: ${{ secrets.RELEASE_KEYSTORE_BASE64 != '' }}
```

### Technical Explanation
GitHub Actions workflow syntax strictly prohibits referencing the `secrets` context inside job-level `if:` expressions during workflow evaluation prior to runner dispatch. Evaluating `secrets` at the job level causes a workflow syntax parsing error:
`The 'secrets' context is not allowed in job-level 'if' expressions.`
This syntax error caused GitHub Actions to fail the entire workflow run at parse time before any job could execute.

### Resolution Implemented
1. Removed `secrets.*` references from job-level `if` conditionals.
2. Re-architected job execution conditions using supported GitHub Actions contexts (`github.event_name`, `github.ref`, `startsWith(...)`):
   ```yaml
   # VALID SYNTAX (Phase F2.3.1):
   jobs:
     android-release-bundle:
       if: ${{ github.event_name == 'workflow_dispatch' || startsWith(github.ref, 'refs/tags/v') || (github.event_name == 'push' && github.ref == 'refs/heads/main') }}
       environment: production-release
   ```
3. Moved secret presence verification into process `env:` variables and step-level execution scripts inside `android-release-bundle`.

---

## 3. Workflow & Build Script Modifications

1. [`.github/workflows/android-and-deno-ci.yml`](file:///D:/Android_Studio/LearnHub/.github/workflows/android-and-deno-ci.yml):
   - **`deno-verification`**: Expanded test execution to run the full Deno test suite (`deno test --allow-env --reporter=pretty supabase/functions/`).
   - **`android-build-and-unit-tests`**: Added synthetic staging environment variables (`SUPABASE_STAGING_URL`, `SUPABASE_STAGING_PROJECT_REF`, `SUPABASE_STAGING_PUBLISHABLE_KEY`) and added staging validation and assembly step (`:app:validateStagingConfig :app:assembleStaging`).
   - **`android-release-bundle`**: Replaced invalid job `if:` context, assigned `environment: production-release`, passed base64 secret via step `env:`, added `chmod 600`, `keytool` alias validation, `trap 'rm -f release.keystore' EXIT`, and an explicit `if: always()` cleanup step.
2. [`app/build.gradle.kts`](file:///D:/Android_Studio/LearnHub/app/build.gradle.kts):
   - Updated `resolveDefaultEnvVar`, `resolveStagingEnvVar`, and `resolveKeystoreProp` to ensure environment variables set in CI take precedence over local property files.
3. [`PhaseF231SecurityUnitTest.kt`](file:///D:/Android_Studio/LearnHub/app/src/test/java/com/example/learnhub/PhaseF231SecurityUnitTest.kt):
   - Added unit test coverage for logger redaction, staging validation rules, release signing guard properties, and synthetic CI environment safety.

---

## 4. Protected Release & Keystore Handling Architecture

```
                                  ┌──────────────────────────────────────────┐
                                  │      Protected Release Trigger           │
                                  │ (workflow_dispatch / tag v* / main push) │
                                  └────────────────────┬─────────────────────┘
                                                       │
                                                       ▼
                                  ┌──────────────────────────────────────────┐
                                  │   Environment: production-release       │
                                  │   - Protected secrets & reviewers        │
                                  └────────────────────┬─────────────────────┘
                                                       │
                                                       ▼
                                  ┌──────────────────────────────────────────┐
                                  │ Step: Secure Decode & Verify Keystore    │
                                  │ 1. KEYSTORE_BASE64 via process env:      │
                                  │ 2. Decode to release.keystore            │
                                  │ 3. Apply chmod 600                       │
                                  │ 4. keytool alias/password validation     │
                                  │ 5. EXIT trap cleanup                     │
                                  └────────────────────┬─────────────────────┘
                                                       │
                                                       ▼
                                  ┌──────────────────────────────────────────┐
                                  │ Step: Build Signed Release AAB & APK     │
                                  │ - ./gradlew :app:bundleRelease           │
                                  │ - Fail-closed if signing is incomplete   │
                                  └────────────────────┬─────────────────────┘
                                                       │
                                                       ▼
                                  ┌──────────────────────────────────────────┐
                                  │ Step: Clean Up Temporary Keystore File   │
                                  │ - if: always() -> rm -f release.keystore │
                                  └──────────────────────────────────────────┘
```

---

## 5. Summary of Remaining Release Blockers (Prior to Phase F3 Cut)

1. Provisioning actual production upload keystore secrets (`RELEASE_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) in the `production-release` GitHub Environment.
2. Adding `google-services.json` to secure secrets and declaring Firebase Crashlytics dependency.
3. Verifying application package identity (`com.example.learnhub`) on Google Play Console.
