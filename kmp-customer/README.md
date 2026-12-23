# MeriIbadat KMP customer foundation

This is an isolated Kotlin Multiplatform build alongside the existing Android application.
The legacy app remains available while shared customer functionality is migrated incrementally.

## Targets

- Android KMP library (minimum SDK 24, compile SDK 36)
- iOS arm64 and simulator arm64
- Web via Kotlin/Wasm

## Current foundation

- Selectable Hanafi, Shafi, Maliki and Hanbali preferences.
- Calculation method and timetable authority preferences.
- Distinct calculated prayer start times and verified Masjid-published Jamaat times.
- Multi-Qari Quran audio preference model with licensing/attribution metadata.
- Pastel sage, mint, soft-gold and blush-pink design tokens.

## Build

Use Gradle 9.8.1 and JDK 17 or newer:

```bash
gradle -p kmp-customer :shared:allTests
gradle -p kmp-customer :shared:compileKotlinAndroid
gradle -p kmp-customer :shared:compileKotlinWasmJs
```

iOS compilation requires macOS with Xcode:

```bash
gradle -p kmp-customer :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64
```

The first implementation phase deliberately does not replace the legacy app or embed unverified
prayer times, copyrighted Quran assets, API credentials, or unapproved Masjid data.
