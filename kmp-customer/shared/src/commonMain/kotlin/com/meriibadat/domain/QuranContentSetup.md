# Qalbora Quran content integration

## Product selection
- Arabic scripts: Uthmani and Indo-Pak as separate editions.
- Translation languages: English, Hindi and Urdu.
- Offline: Arabic only; translations and recitation audio online.
- Do not transform one Arabic edition into the other.

## Rights and attribution
Quran Foundation content may be displayed inside Qalbora under its Developer Terms. Show “Quran data provided by Quran Foundation.” in Settings > Sources & Credits. Attribute each translation and recitation to the exact resource author/rights holder returned by the resource catalogue. Do not redistribute raw API data or commit Quran Foundation content to this public repository.

Offline Quran Foundation content must be obtained and maintained through Content Sync, not ordinary Content API responses. Sync at least every seven days when connectivity permits and apply corrections/removals. Translation responses from ordinary Content APIs are online-only and must not be retained beyond the one-week limit. Never put a Quran Foundation client secret in the app.

Tanzil is an alternative for verbatim Quran text. Its license permits verbatim app use when the source is clearly indicated and linked, and the copyright notice is retained; modifying the text is not permitted. Confirm the exact downloadable editions and notices before importing either script.

## Required backend contract
- GET /quran/chapters -> { "chapters": [...] }
- GET /quran/chapters/{chapterId}/verses?translation_ids={comma-separated-resource-ids} -> { "verses": [...] }

The backend must hold Quran Foundation credentials, use OAuth2 client credentials and approved granular scopes, resolve English/Hindi/Urdu translation resource IDs dynamically, return exact script text and translation attribution, implement Content Sync, enforce weekly refresh, keep ordinary translation responses online-only, and use TLS/rate limiting.

## KMP persistence
Implement QuranContentStore with SQLDelight or the selected multiplatform database on Android and iOS. Persist chapter metadata and Arabic script editions only from a valid Content Sync snapshot. Store sync timestamps and source version IDs. Keep online translations in memory for the reading session.

## Release validation
- Verify all 114 chapters and verse counts against source metadata.
- Verify both Arabic script editions, diacritics and verse boundaries.
- Verify translator name, edition, license and attribution for each language.
- Test airplane mode, stale sync, interrupted sync, corrections, deletions and low storage.
- Obtain qualified Quran review before production.