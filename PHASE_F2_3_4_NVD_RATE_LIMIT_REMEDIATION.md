# Phase F2.3.4: OWASP NVD Rate-Limit Remediation Report

## 1. Executive Summary

Phase F2.3.4 resolves the OWASP Dependency-Check NVD API rate-limit failure (`HTTP 429`) encountered in GitHub Actions run `51256211893` on `origin/fix/phase-f2.3.1-ci-remediation` without weakening dependency security checks or bypassing vulnerability reporting.

The remediation implements GitHub Actions persistent caching (`actions/cache@v4`) for NVD SQLite database files combined with unauthenticated NVD rate-limit request delay controls (`10000ms`), retry backoff policies (`maxRetryCount = 10`), and 24-hour cache validity rules (`validForHours = 24`) in Gradle build configuration.

---

## 2. Root Cause Analysis of OWASP Run `51256211893` Failure

### Symptom
The `android-build-and-unit-tests` job failed at step `Run Dependency Security Audit` with:
`org.owasp.dependencycheck.data.nvd.api.NvdApiException: NVD Returned Status Code: 429`

### Technical Cause
The National Vulnerability Database (NVD) enforces an unauthenticated API rate limit of 8 requests per 30-second window across shared IP blocks. On GitHub-hosted runners (which share public IP pools), unauthenticated OWASP Dependency-Check requests fetching NVD CVE JSON feeds from scratch routinely trigger `HTTP 429 Too Many Requests` responses.

### Resolution
1. **GitHub Actions Persistent Cache**: Added `actions/cache@v4` step in `.github/workflows/android-and-deno-ci.yml` caching `~/.gradle/dependency-check-data` across CI runs.
2. **NVD Request Delay**: Configured `nvd.delay = if (unauthenticated) 10000 else 2000` in [`app/build.gradle.kts`](file:///D:/Android_Studio/LearnHub/app/build.gradle.kts), spacing unauthenticated API calls to respect NVD's rate limit window.
3. **Retry Backoff**: Set `nvd.maxRetryCount = 10` for resilient exponential retries on transient 429 responses.
4. **Cache Validity**: Configured `nvd.validForHours = 24` so restored SQLite database files are reused directly without querying NVD API on every build.

---

## 3. Preserved Security & Quality Invariants

- **Zero Security Weakening**: `failBuildOnCVSS = 7.0f` remains strictly enforced.
- **No `continue-on-error`**: Vulnerability audit failures are NOT hidden or suppressed.
- **Zero-Secret Ordinary CI**: Ordinary CI continues to run without requiring secrets or exposing API keys.
- **Genuine Vulnerability Analysis**: Full dependency scans are performed against up-to-date NVD database snapshots.
