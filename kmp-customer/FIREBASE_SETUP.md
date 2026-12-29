# Firebase setup

Firebase project: `qalbora-5a2f0` (sender ID `38421204930`).

## Android

- `app/google-services.json` is the Firebase Console configuration for the current Android application ID `com.qalbora.app`.
- The JSON also retains the legacy `com.meriibadat` client registration.
- The root Google Services Gradle plugin and Firebase Cloud Messaging SDK are enabled in Gradle.

## iOS

- `iosApp/GoogleService-Info.plist` is registered for bundle ID `com.qalbora.app`.
- This repository currently contains shared iOS KMP framework sources but no native iOS app/Xcode project. When the host app project is added, add this plist to the app target's resources and configure APNs in Firebase.

## Remaining FCM delivery integration

Adding the SDK/configuration does not by itself deliver notifications. The app still needs device-token acquisition and authenticated token registration with Qalbora Backend; the backend needs an FCM HTTP v1 sender and delivery worker. iOS additionally needs APNs capability/credentials and native notification delegate handling. Do not send notifications until the user's app-level and OS-level notification permissions/preferences are enabled.
