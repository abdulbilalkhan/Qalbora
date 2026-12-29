# QALBORA — Kotlin Multiplatform customer application

**QALBORA (قلب)** — *Connect With Your Faith.*

The root repository Gradle build includes this directory as the source location for the Android app and shared KMP module.

- `app/`: Android application shell.
- `shared/`: shared Compose Multiplatform UI and domain logic.
- Shared targets: Android, iOS device/simulator, Wasm browser and JVM host tests.

This is the sole customer-app codebase on the modernization branch. Legacy Java/XML app sources and the duplicate KMP prototype are not retained here.

Feature cards in the current home screen are navigation placeholders, not completed feature implementations. Prayer calculations, location, alarms, Quran content/audio, Qibla, Masjid verification and Ramadan data must be integrated with tested providers and licensed/approved sources before production.

## Firebase push notifications (Android)

- The Android app uses the Firebase project configuration in `app/google-services.json`.
- FCM token refresh and app-start token registration are implemented. Registration is sent only when Android notification permission is granted and a signed-in Supabase session is available.
- Configure the backend URL at build time; do not commit environment-specific production endpoints:

```bash
./gradlew :app:assembleDebug -PQALBORA_BACKEND_BASE_URL=https://<your-deployed-qalbora-backend>
```

- The backend must be deployed with Supabase JWT verification, database connectivity, `PUSH_TOKEN_ENCRYPTION_KEY` (Base64-encoded 32-byte key), and `FIREBASE_SERVICE_ACCOUNT_JSON` configured as deployment secrets. Apply database migration V008 before enabling token registration.
- Token registration endpoint: `POST /api/v1/me/device-tokens`. The client sends the Firebase token only over HTTPS with the signed-in user's bearer token.
- iOS push delivery still requires a native iOS app target, Firebase iOS configuration, APNs credentials, permission/token handling and an iOS registration implementation. This repository currently contains shared iOS KMP sources but no native iOS app target, so iOS push is not yet complete.
