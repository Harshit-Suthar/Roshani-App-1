# Phase F2.3.6: Dependency Inventory & Upgrade Audit

## 1. Overview & Upgrade Strategy

This document details all direct and transitive dependency versions in LearnHub Android application and buildscript classpaths, along with dependency upgrades performed in Phase F2.3.6.

---

## 2. Direct Application Dependencies & Upgrades

| Dependency Group & Name | Previous Version | Upgraded Version | Scope | Justification & Compatibility |
| :--- | :---: | :---: | :--- | :--- |
| `io.ktor:ktor-client-android` | `3.0.3` | **`3.1.1`** | Runtime (`implementation`) | Upgraded to latest maintenance release; full coroutine/network API compatibility preserved. |
| `io.github.jan-tennert.supabase:bom` | `3.5.0` | `3.5.0` | Runtime (`platform`) | Stable Supabase Kotlin SDK BOM. |
| `androidx.room:room-runtime` | `2.8.5` | `2.8.5` | Runtime (`implementation`) | Stable Room runtime & KSP compiler. |
| `androidx.media3:media3-exoplayer` | `1.9.0` | `1.9.0` | Runtime (`implementation`) | Stable Media3 ExoPlayer. |
| `androidx.profileinstaller:profileinstaller` | `1.4.1` | `1.4.1` | Runtime (`implementation`) | Stable ProfileInstaller. |
| `androidx.core:core-ktx` | `1.20.0` | `1.20.0` | Runtime (`implementation`) | Android Core KTX. |

---

## 3. Transitive & Buildscript Tooling Classification

- **`org.xerial:sqlite-jdbc`**: Transitive dependency of Detekt CLI / Gradle plugins (`io.gitlab.arturbosch.detekt`). Used solely during build-time static code analysis. Not packaged into target Android APKs.
- **`ch.qos.logback:logback-classic` & `logback-core`**: Transitive dependency of Detekt / Ktlint buildscript plugins. Not packaged into target Android APKs (Android runtime uses `Logcat` / `SLF4J-Android`).
- **`org.apache.httpcomponents:httpclient`**: Transitive dependency of buildscript tooling.
- **`org.apache.commons:commons-lang3`**: Transitive dependency of buildscript tooling.
