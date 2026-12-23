# QALBORA — Connect With Your Faith

**QALBORA (قلب)** is a Kotlin Multiplatform faith companion for prayer, Quran, remembrance and community.

## Project structure

The repository has one Gradle build at its root. The Android application and shared KMP module are located under `kmp-customer/`.

- `kmp-customer/app` — Android application entry point.
- `kmp-customer/shared` — shared Compose Multiplatform UI and domain layer.
- Targets planned/configured: Android, iOS device/simulator, Kotlin/Wasm Web and JVM host tests.

The old Java/XML Android application and duplicate KMP prototype have been removed from this modernization branch. The `master` branch remains unchanged until this branch is reviewed and merged.

## Product and safety principles

- Prayer calculation method and madhhab/Asr convention must be selected explicitly.
- Calculated prayer starts and verified Masjid-published Jamaat times remain separate.
- Ramadan calculation and local moon-sighting confirmation are represented distinctly.
- Quran, Hadith, recitation audio and other religious content must be licensed and attributed.
- The app does not invent prayer times, Masjid approvals, religious rulings or content sources.
- Permissions are requested only when the user enables the feature that needs them.

See [product architecture](docs/PRODUCT_AND_ARCHITECTURE.md), [Android permission matrix](docs/ANDROID_PERMISSION_MATRIX.md), [client integration contract](docs/CLIENT_INTEGRATION_CONTRACT.md), and [end-to-end delivery checklist](docs/END_TO_END_DELIVERY_CHECKLIST.md).

## Build

Use JDK 17 and run:

```bash
./gradlew :shared:jvmTest :shared:compileKotlinAndroid :shared:compileKotlinWasmJs :app:assembleDebug
```

iOS framework compilation requires macOS with Xcode installed.

## Platform architecture

The planned separation into customer app, admin app, backend and database repositories is documented in [Platform Repository Architecture](docs/PLATFORM_REPOSITORY_ARCHITECTURE.md).
