# MeriIbadat — Customer App Modernization

## Product direction
Build a respectful, privacy-conscious Islamic companion for Android, iOS and Web using Kotlin Multiplatform (KMP) and Compose Multiplatform. The existing Java Android application remains intact during migration. This branch is additive; do not remove or rewrite legacy flows until equivalent functionality is validated.

## Reference and differentiation
Use public feature descriptions of Al Siraat and other Islamic companion apps as product inspiration only. Do not copy proprietary source code, branding, artwork, UI assets, Quran audio, translations, or other licensed content. Acquire Quran text, translations, recitations, hadith and scholarly content from sources whose licenses and attribution requirements permit redistribution.

## Customer-facing feature modules
1. Prayer times: GPS or manually selected location; Fajr, sunrise, Dhuhr, Asr, Maghrib, Isha; calculation method; madhhab/Asr rule; high-latitude rule; manual minute adjustments; monthly timetable; next-prayer countdown; offline cache.
2. Masjid: nearby discovery, map/list, user-selected masjid, masjid-specific Jamaat schedules, Jumu'ah and announcements. Clearly label calculated prayer start times separately from masjid-published congregation times.
3. Azaan and reminders: per-prayer enable/disable, full or short adhan where licensed, notification-only/vibration/silent modes, pre-prayer reminders, quiet hours, platform-specific scheduling and permission handling.
4. Qibla: bearing to Kaaba, compass sensor, calibration guidance, map fallback and accuracy indicators.
5. Quran: complete 114 surahs, Arabic Mushaf text, translations, transliteration, tafsir where licensed, search, bookmarks, notes, reading progress, reciter catalogue, background playback, verse repeat, audio downloads and offline reading/listening.
6. Ramadan and fasting: location-aware Sehri/Fajr and Iftar/Maghrib timetable, Hijri dates, fasting tracker, reminders, Taraweeh information and configurable moon-sighting/calendar adjustments. Display the calculation/calendar source and local authority override; never present predicted dates as confirmed moon sightings.
7. Tasbih and worship: counter, custom dhikr and targets, haptics, saved sessions and history.
8. Daily content: duas, azkar, hadith with collection/reference, 99 Names of Allah, daily ayah/hadith/dua, prayer and wudu guides, Hajj/Umrah guides, Islamic calendar and learning content.
9. Localization/accessibility: English, Arabic, Urdu, Hindi and Bengali initial locales; full RTL; adjustable text; dark/light themes; accessible controls.

## Religious correctness and trust
- Prayer calculation is a configurable calculation, not a fatwa. Expose the named calculation method and madhhab/Asr convention and explain differences.
- Never silently choose a scholar, school, or local authority on behalf of the user. Allow a user to select a recognized method and optionally prefer an approved local masjid schedule.
- Scholar/masjid-submitted content must show author/organization, source, review status, effective dates and revision history.
- Ramadan Sehri/Iftar schedules must identify the calculation source and local authority; allow local verified timetable overrides.
- Quran text/audio/translation and hadith content must be sourced, checked, attributed and licensed. Do not fabricate religious text or citations.

## Technical architecture
- Shared KMP modules: core:model, core:common, core:database, core:network, core:location, core:prayer, core:qibla, core:notifications-contract, feature:quran, feature:tasbih, feature:calendar, feature:masjid, feature:settings.
- UI: Compose Multiplatform with Android, iOS and Web targets, subject to supported platform APIs and dependency compatibility.
- Persistence: SQLDelight for shared structured/offline data; platform storage for large audio downloads.
- Networking: Ktor client with typed DTOs, retries, timeouts, TLS validation and explicit API error models.
- Dependency injection: Koin or another KMP-compatible DI solution.
- Backend: provider-neutral API boundary. Evaluate Supabase/PostgreSQL or a self-hosted backend for accounts, masjid directory, schedules, scholar approvals, content publishing and notification orchestration. Do not put privileged service keys in clients.
- Push: FCM for Android/Web where supported and APNs for iOS, behind a server-side notification service.
- Platform adapters: Android exact-alarm/notification permissions and reboot rescheduling; iOS local notification limits and background execution; Web Push/service worker constraints. Do not promise identical background behavior across platforms.
- Privacy: request location only when needed, support manual location, minimize retained personal data, provide account/data deletion and document permissions.

## Future admin portal (separate product phase)
A later scholar/masjid admin web portal will support verified organization onboarding, role-based access, masjid profiles, prayer/Jamaat and Ramadan timetable publishing, content submission, review/approval workflow, audit log, scheduled announcements and push campaigns. Customer apps consume only published/approved records. Admin credentials and write permissions must never ship in customer apps.

## Migration plan
Phase 0: baseline audit, protect legacy app, document API contracts, choose religious defaults with owner input, define data/licensing sources.
Phase 1: KMP multi-platform shell, design system, localization, navigation, settings and offline persistence.
Phase 2: prayer calculation and location; comparison tests against trusted reference schedules; masjid schedule integration.
Phase 3: notifications/adhan, Qibla and Ramadan timetable.
Phase 4: Quran reader, audio catalogue/download/offline playback, bookmarks and progress.
Phase 5: Tasbih, duas, hadith, calendar and guides.
Phase 6: backend integration, privacy/security review, platform QA, accessibility and release pipelines.
Phase 7: separate scholar/masjid admin portal and approval workflows.

## Acceptance criteria
- Existing master branch remains unchanged during modernization.
- Prayer calculations are tested across locations, dates, time zones, daylight-saving transitions and supported calculation/madhhab settings.
- Masjid-published Jamaat times are never conflated with calculated prayer start times.
- Notification permissions and scheduling are tested on current supported Android/iOS versions and web browsers; failures and disabled permissions are surfaced clearly.
- Quran text and audio metadata include source/licensing/attribution; offline downloads resume safely and can be removed.
- Android, iOS and Web builds have CI checks and platform-specific smoke tests before release.
- No placeholder religious timings, fabricated Quran/hadith content, fake reciter names, or unverified scholar endorsements in production.
