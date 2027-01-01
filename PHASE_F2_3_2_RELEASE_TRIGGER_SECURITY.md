# Phase F2.3.2: Release Trigger Security & Keystore Isolation Architecture

## 1. Release Workflow Trigger Restrictions

The signed release job (`android-release-bundle`) is strictly prohibited from running on arbitrary feature branches (`fix/*`, `feat/*`, `ci/*`, `integration/*`).

### Job-Level Condition (`if:`)
```yaml
if: ${{ (github.event_name == 'push' && (github.ref == 'refs/heads/main' || startsWith(github.ref, 'refs/tags/v'))) || (github.event_name == 'workflow_dispatch' && (github.ref == 'refs/heads/main' || startsWith(github.ref, 'refs/tags/v'))) }}
```

### Context Safety Guarantee
- Evaluates using ONLY valid GitHub event and reference contexts (`github.event_name`, `github.ref`, `startsWith(...)`).
- Contains no references to `secrets.*` in the job-level `if:` expression.
- Pull requests and ordinary feature branch pushes skip `android-release-bundle` gracefully without failing ordinary CI checks.

---

## 2. Protected GitHub Environment Architecture (`production-release`)

The release job requires the `production-release` GitHub Environment:

```yaml
jobs:
  android-release-bundle:
    environment: production-release
```

### Required Manual GitHub Repository Configuration
Because repository environment settings cannot be modified via Git commits, the following manual configuration must be completed by the repository owner in GitHub Settings:

1. **Navigate**: GitHub Repository -> Settings -> Environments -> Create `production-release`.
2. **Deployment Branches**: Set Deployment branches to "Selected branches and tags" -> Add `main` and `v*`. Prohibit feature branches.
3. **Required Reviewers**: Enable required reviewers and assign release engineering leads.
4. **Environment Secrets**: Configure `RELEASE_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` inside the `production-release` environment.

---

## 3. Secure Keystore Handling Verification

1. **Process Environment Passing**: Base64 keystore data is passed to process scripts via `env: RELEASE_KEYSTORE_BASE64: ${{ secrets.RELEASE_KEYSTORE_BASE64 }}`. Secrets are NEVER interpolated into shell command strings.
2. **File Permissions**: Temporary keystore file permissions are restricted immediately upon base64 decoding: `chmod 600 release.keystore`.
3. **`keytool` Identity Validation**: Keystore alias and password validity are verified using `keytool` before Gradle invocation.
4. **Cleanup Traps**: Shell exit traps (`trap 'rm -f release.keystore' EXIT`) and post-step cleanup (`if: always() -> rm -f release.keystore`) ensure that `release.keystore` is deleted on success, failure, or cancellation.
5. **No Credentials in Logs/Artifacts**: `keytool` stdout/stderr is redirected to `/dev/null`. Keystore files are excluded from workflow artifact upload paths.
