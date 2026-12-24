# QALBORA — Kotlin Multiplatform customer application

**QALBORA (قلب)** — *Connect With Your Faith.*

The root repository Gradle build includes this directory as the source location for the Android app and shared KMP module.

- `app/`: Android application shell.
- `shared/`: shared Compose Multiplatform UI and domain logic.
- Shared targets: Android, iOS device/simulator, Wasm browser and JVM host tests.

This is the sole customer-app codebase on the modernization branch. Legacy Java/XML app sources and the duplicate KMP prototype are not retained here.

Feature cards in the current home screen are navigation placeholders, not completed feature implementations. Prayer calculations, location, alarms, Quran content/audio, Qibla, Masjid verification and Ramadan data must be integrated with tested providers and licensed/approved sources before production.
