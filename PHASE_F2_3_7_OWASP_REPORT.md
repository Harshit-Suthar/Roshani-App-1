# Phase F2.3.7: OWASP Dependency Check Report & Artifact Upload Configuration

## 1. Executive Summary

This document details the configuration for OWASP Dependency-Check report generation and GitHub Actions artifact upload configured in Phase F2.3.7.

---

## 2. Report Output & Artifact Upload Setup

In [`.github/workflows/android-and-deno-ci.yml`](file:///D:/Android_Studio/LearnHub/.github/workflows/android-and-deno-ci.yml), the `Upload Android unit test, lint and build reports` step uses `if: always()` to ensure that `dependency-check-report.html` and `dependency-check-report.json` are uploaded as workflow artifacts even if the security audit or build steps fail:

```yaml
      - name: Upload Android unit test, lint and build reports
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: android-unit-and-lint-reports
          if-no-files-found: ignore
          path: |
            app/build/reports/tests/
            app/build/reports/lint-results-debug.*
            app/build/reports/lint-results-release.*
            app/build/reports/dependency-check-report.*
            app/build/outputs/apk/debug/
            app/build/outputs/apk/staging/
```

---

## 3. Availability for Independent Verification

- **Artifact Name**: `android-unit-and-lint-reports`
- **Contained Files**:
  - `app/build/reports/dependency-check-report.html`
  - `app/build/reports/dependency-check-report.json`
- **Verification Benefit**: Enables independent security auditors to download and inspect full vulnerability scan logs, CPE matches, and suppression evaluations directly from the GitHub Actions run UI.
