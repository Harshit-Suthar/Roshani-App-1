# Phase F2.3.6: NVD Database Cache Verification Report

## 1. Overview & Cache Key Alignment

Phase F2.3.6 verifies the end-to-end caching architecture for OWASP Dependency-Check database files between Gradle build logic and GitHub Actions runner caches.

---

## 2. Directory Alignment Matrix

| Layer | Configured Directory Path | Path Verification |
| :--- | :--- | :--- |
| **Gradle Build Script** | `${rootProject.layout.projectDirectory}/.gradle/dependency-check-data` | Configured in `app/build.gradle.kts` |
| **Actions Cache Restore** | `.gradle/dependency-check-data` & `~/.gradle/dependency-check-data` | Configured in `.github/workflows/android-and-deno-ci.yml` |
| **Actions Cache Save** | `.gradle/dependency-check-data` & `~/.gradle/dependency-check-data` | Configured with `if: always()` |

---

## 3. Workflow Cache Key Consistency

```yaml
      - name: Restore OWASP Dependency Check Data Cache
        uses: actions/cache/restore@v4
        with:
          path: |
            ~/.gradle/dependency-check-data
            .gradle/dependency-check-data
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
          key: owasp-dependency-check-data-${{ runner.os }}-${{ hashFiles('**/build.gradle.kts') }}
```

### Verification Findings
- **Restore & Save Keys**: Identical key strings (`owasp-dependency-check-data-${{ runner.os }}-${{ hashFiles('**/build.gradle.kts') }}`) ensure that data saved on push runs is matched directly on subsequent workflow triggers.
- **Cache Persistence**: `if: always()` guarantees the NVD SQLite database is saved even if test or build steps fail.
- **`nvd.validForHours = 24`**: Cached SQLite data is reused for 24 hours without hitting NVD API endpoints.
