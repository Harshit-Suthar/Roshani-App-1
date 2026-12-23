# Phase F2.3.5: OWASP NVD Database Cache Verification Report

## 1. Overview & Root Cause Analysis

In GitHub Actions run `51258196188`, OWASP Dependency-Check took 42 minutes downloading NVD data from scratch because:
1. `actions/cache@v4` was configured to save cache only on job success (`if: success()`). When `dependencyCheckAnalyze` failed due to CVSS 7.0 threshold, post-job cache save was skipped.
2. The OWASP plugin runtime data directory was not explicitly anchored across Linux Ubuntu runner home and Gradle build directory.

---

## 2. Hardened Actions Cache Architecture

In [`.github/workflows/android-and-deno-ci.yml`](file:///D:/Android_Studio/LearnHub/.github/workflows/android-and-deno-ci.yml), cache restoration and saving are separated into explicit steps:

```yaml
      - name: Restore OWASP Dependency Check Data Cache
        uses: actions/cache/restore@v4
        with:
          path: |
            ~/.gradle/dependency-check-data
            .gradle/dependency-check-data
            app/build/dependency-check-data
          key: owasp-dependency-check-data-${{ runner.os }}-${{ hashFiles('**/build.gradle.kts') }}
          restore-keys: |
            owasp-dependency-check-data-${{ runner.os }}-

      - name: Run Dependency Security Audit
        env:
          NVD_API_KEY: ${{ secrets.NVD_API_KEY }}
        run: ./gradlew :app:dependencyCheckAnalyze --no-daemon --stacktrace

      - name: Save OWASP Dependency Check Data Cache
        if: always()
        uses: actions/cache/save@v4
        with:
          path: |
            ~/.gradle/dependency-check-data
            .gradle/dependency-check-data
            app/build/dependency-check-data
          key: owasp-dependency-check-data-${{ runner.os }}-${{ hashFiles('**/build.gradle.kts') }}
```

---

## 3. Key Caching Benefits

- **`if: always()`**: `actions/cache/save@v4` runs even if `dependencyCheckAnalyze` encounters a build failure or finding threshold breach, preserving the downloaded NVD SQLite database for subsequent runs.
- **Deterministic Paths**: Caches both `~/.gradle/dependency-check-data` and `.gradle/dependency-check-data` on Ubuntu runners.
- **`nvd.validForHours = 24`**: Cached NVD data is reused directly for 24 hours without querying the NVD API.
- **Step-Scoped `NVD_API_KEY`**: Reads `secrets.NVD_API_KEY` if configured in repository secrets; falls back to unauthenticated 10-second delay and 10 retries if absent.
