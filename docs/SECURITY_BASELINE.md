# Qalbora customer app security baseline

## Android release hardening
- Release builds enable R8 minification/obfuscation and resource shrinking; debug builds are not release artifacts.
- Android backup is disabled and cleartext HTTP is disabled.
- Ship only signed release builds. Keep signing keys outside source control and restrict CI signing access.
- Never embed Supabase service-role keys, database credentials, payment secrets or privileged API keys in the app. Anything shipped in an APK can be extracted.
- Store refresh/session credentials only through platform-protected secure storage (Android Keystore-backed encrypted storage; iOS Keychain). Never store bearer tokens in plain preferences, files, logs or analytics.
- Do not trust client-side role checks, hidden screens, obfuscation or integrity checks as authorization. The API must enforce identity, permissions and object ownership on every request.

## Runtime and network protections
- Use HTTPS only; reject cleartext traffic. Keep certificate pinning as a deliberate operational decision with backup pins, rotation and recovery design rather than pinning a single short-lived certificate.
- Validate server certificates normally; never install trust-all managers or accept all hostnames.
- Add Play Integrity/App Attest as server-verified risk signals for sensitive actions, with a safe recovery path for unsupported devices. These are defense-in-depth, not substitutes for server authorization.
- Detect rooted/jailbroken or instrumented environments as risk signals where appropriate; do not rely on client detection to protect server data.
- Minimize clipboard, screenshot, notification and deep-link exposure for sensitive data. Validate and allow-list all deep links and exported Android components.

## Data and privacy
- Minimize local personal data, encrypt sensitive cached data, define cache expiry and clear user data on logout.
- Redact tokens, credentials, private user data and content moderation details from logs/crash reports.
- Use least-privilege permissions and request runtime permissions only when the feature needs them.

## Release verification
- Inspect the signed release artifact and confirm R8 mapping files are stored privately for crash symbolication, never published with the APK.
- Test repackaging, tampering, emulator/root, debugging, instrumentation, deep-link abuse, token replay, account takeover and API authorization.
- Run CodeQL, dependency review, secret scanning, mobile SAST/DAST and independent penetration testing before public release.
- Obfuscation raises reverse-engineering cost; it cannot prevent determined analysis of client code. Secrets and enforcement must remain server-side.
