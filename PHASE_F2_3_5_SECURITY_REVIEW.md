# Phase F2.3.5: Security & Permission Review Document

## 1. Overview & Security Invariants

This document details the security verification of the GitHub Actions pipeline, secret isolation controls, NVD caching safety, and staging boundary checks implemented in `fix/phase-f2.3.1-ci-remediation`.

---

## 2. GitHub Actions Security Controls

### A. Zero-Secret Ordinary CI
- Ordinary pull requests and feature branch pushes run `deno-verification`, `android-build-and-unit-tests`, and `android-instrumented-tests` with **zero access to release credentials**.
- `NVD_API_KEY` is passed scoped ONLY to `Run Dependency Security Audit` step (`NVD_API_KEY: ${{ secrets.NVD_API_KEY }}`). If absent in fork PRs or unconfigured, Dependency-Check falls back to unauthenticated 10-second delay and 10 retries.

### B. NVD Cache Safety
- `actions/cache/save@v4` with `if: always()` saves ONLY public vulnerability database files (`~/.gradle/dependency-check-data`).
- Cache keys (`owasp-dependency-check-data-${{ runner.os }}-${{ hashFiles('**/build.gradle.kts') }}`) are scoped deterministically.

### C. Protected Release Job Isolation
- `android-release-bundle` is restricted to `main` branch pushes, `v*` tags, or `workflow_dispatch` on `main`/`v*` under `environment: production-release`.
- Keystore secrets are passed via process `env:` variables, decoded to `release.keystore`, restricted with `chmod 600`, validated with `keytool`, and cleaned up automatically via shell traps and `if: always()` steps.

### D. Staging Safety
- `validateStagingConfig` rejects production project reference `kwglzrrtjukqjdwzcprn` and secret keys (`sb_secret_*`).
