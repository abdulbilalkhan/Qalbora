# MeriIbadat Customer (Kotlin Multiplatform)

This is an isolated KMP customer-app foundation. The legacy Android application remains in the repository's existing `app/` module and is not deleted or modified by this phase.

## Targets
- Android library target (min SDK 23)
- iOS device and simulator frameworks
- WebAssembly browser executable

## Build
Requires JDK 17+, Android SDK 36 for Android tasks, and Gradle 8.14+.
From this directory:

```bash
gradle tasks
gradle :shared:allTests
gradle :shared:assembleRelease
gradle :shared:compileKotlinIosArm64
gradle :shared:wasmJsBrowserDevelopmentExecutableCompileSync
```

iOS compilation requires a macOS host with Xcode. Android SDK and toolchain availability are required for Android compilation.

## Phase 1 scope
- Establish multiplatform targets and shared Compose UI entry point.
- Model four madhhabs and independent calculation authority/local verified schedule provenance.
- Model licensed Quran editions, reciters and offline downloads.
- Add common unit tests for schedule invariants.

Prayer calculation algorithms, GPS/compass/alarms, network services, Quran catalog/audio delivery and production backend integrations are intentionally subsequent phases. No fabricated prayer times or Quran assets are bundled.
