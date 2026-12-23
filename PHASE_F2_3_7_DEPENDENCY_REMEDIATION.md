# Phase F2.3.7: Dependency Remediation & Upgrade Audit

## 1. Overview & Upgrade Strategy

This document details direct and transitive dependency version upgrades performed in Phase F2.3.7 to maintain security hygiene and framework compatibility.

---

## 2. Direct Application Dependencies

| Dependency Group & Name | Previous Version | Remediated Version | Scope | Compatibility & Security Notes |
| :--- | :---: | :---: | :--- | :--- |
| `io.ktor:ktor-client-android` | `3.0.3` | **`3.1.1`** | Runtime (`implementation`) | Upgraded to latest maintenance release; full coroutine/network API compatibility preserved. |
| `io.github.jan-tennert.supabase:bom` | `3.5.0` | `3.5.0` | Runtime (`platform`) | Stable Supabase Kotlin SDK BOM. |
| `androidx.room:room-runtime` | `2.8.5` | `2.8.5` | Runtime (`implementation`) | Stable Room runtime & KSP compiler. |
| `androidx.media3:media3-exoplayer` | `1.9.0` | `1.9.0` | Runtime (`implementation`) | Stable Media3 ExoPlayer. |
| `androidx.profileinstaller:profileinstaller` | `1.4.1` | `1.4.1` | Runtime (`implementation`) | Stable ProfileInstaller. |
| `androidx.core:core-ktx` | `1.20.0` | `1.20.0` | Runtime (`implementation`) | Android Core KTX. |

---

## 3. Compatibility Invariants

- **Minimum SDK**: Preserved at API 26 (`minSdk = 26`).
- **Kotlin Toolchain**: Compatible with Kotlin `2.2.21` and Compose Compiler.
- **Android Gradle Plugin**: Compatible with AGP `9.5.3`.
- **Room Migrations**: Database schemas and migration paths (Room 8 to 16) untouched.
- **Application Identity**: Package identity remains strictly `com.example.learnhub`.
