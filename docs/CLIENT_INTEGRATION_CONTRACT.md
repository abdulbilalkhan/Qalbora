# Customer app integration contract

- The customer app is a Kotlin Multiplatform client for Android, iOS and web.
- Product data is fetched from Qalbora Backend `/api/v1`; the app never connects directly to PostgreSQL.
- Supabase Auth is the initial managed identity option. Guest mode should remain available for public prayer/Quran reading until account-only features are needed.
- Store only non-sensitive preferences locally by default. Use platform secure storage for auth session material; never log tokens.
- Request location only when the user enables nearby masjid or location-based prayer times. Always provide manual city/location selection.
- Prayer calculation method, Asr madhhab, timezone and data provenance must be visible and user-controlled.
- Calculated prayer times and verified masjid Jamaat times are separate data types and UI labels.
- Quran, translation, recitation and Hadith datasets must carry source and license metadata before publication or offline download.
- Offline downloads use app-private storage; do not request broad external storage access.
- Notification permission is requested only after the user enables a reminder. Exact-alarm access is optional and must have an inexact fallback.
- Do not request camera, microphone, contacts, phone or background-location permissions unless a separately approved feature requires them.

## Configuration names

- `QALBORA_API_BASE_URL`
- `SUPABASE_URL`
- `SUPABASE_ANON_KEY`

These are placeholders, not secret values. Never embed service-role or database credentials in the app.
