# QALBORA Feature Implementation Roadmap

Status: implementation is in progress. The first Android countdown/reminder code has been committed, but it has not yet passed a build or device test.

## Delivery status — 26 December 2026
- Next-prayer countdown: added to the shared Prayer screen using AlAdhan's location timezone. It counts down to the next of the five obligatory prayer times in the loaded daily schedule.
- Android prayer notifications: per-prayer switches, Android 13+ notification permission request, local inexact AlarmManager reminders, notification channel, and rescheduling after reboot, clock/time-zone changes, and app replacement.
- Current limitations: reminders cover the currently loaded day's schedule only; users must refresh the schedule daily. The sound follows the Android notification channel; a selectable Adhan audio recording is not implemented. iOS, desktop and web currently show platform-unavailable notices. Android build and device behavior remain unverified because no CI run is available yet.


## UI refinement delivery — 26 December 2026
- Dashboard: removed the repeated brand/logo header and redundant Quran/Dua shortcut cards; added a clearer Hijri date display with Arabic month name and Arabic-Indic day/year digits, alongside the Gregorian date.
- Navigation: enlarged bottom navigation symbols and labels; added a shared back-navigation handler for Android system Back, while retaining visible in-screen back actions for feature details and the Quran reader.
- Qibla: opens with an automatic bearing lookup; the compass rose and N/E/S/W labels rotate against the live, declination-corrected phone heading; the Kaaba marker moves to the calculated Qibla direction; and a turn-left/right instruction is shown.
- Verification: source changes are committed, but no Android/iOS/desktop/web build or physical-device compass test has been run. Compass accuracy still depends on device sensors and calibration.

## 1. Next-prayer countdown and Adhan notifications

### Countdown
- Use the prayer schedule returned for the user's selected coordinates and calculation method.
- Parse the provider's local prayer times using the device's local time zone; never assume UTC or hard-code Mumbai.
- Show the next upcoming obligatory prayer (Fajr, Dhuhr, Asr, Maghrib, Isha), its local time, and a live HH:MM:SS countdown.
- Handle day rollover by loading the next day's schedule before the final prayer passes.
- Recalculate when location, calculation method, Asr juristic method, date, or time zone changes.
- Distinguish calculated prayer start times from a Masjid's Jamaat time.

### Notifications
- Provide per-prayer enable/disable controls and a global quiet-hours option.
- Request notification permission contextually and explain Android exact-alarm/battery restrictions where applicable.
- Schedule local notifications on-device; do not rely on a server for a user's daily prayer alerts.
- Reschedule after reboot, time-zone changes, daylight-saving changes, location changes, and schedule-setting changes.
- Make notification sound/vibration configurable and provide a test notification.
- Do not claim an alert is scheduled unless the platform scheduler confirms it.

Acceptance: tests cover all five prayers, past/current times, midnight rollover, permission denied, reboot/time-zone changes, and schedule refresh.

## 2. Prayer tracking and history
- Track each of the five obligatory prayers by local date and prayer name.
- Use explicit states such as prayed, missed, and not recorded; never infer a prayer was missed from an empty record.
- Allow correction of entries and show daily/weekly/monthly summaries.
- Persist records locally first; add optional encrypted account sync only after authentication and access-control work is complete.
- Do not publish streaks or performance scores that shame users.

Acceptance: entries survive app restarts, date boundaries use the device time zone, edits are auditable, and no cloud sync occurs without opt-in.

## 3. Embedded Masjid map with pins
- Replace the current external Google Maps hand-off with an embedded map component (MapLibre/OSM is the preferred open-map direction).
- Render returned Masjid coordinates as pins and show name, distance, address/tags when available, and directions action.
- Request foreground location permission only when the user opens nearby Masjids; retain manual coordinate entry as a fallback.
- Include loading, empty, permission-denied, network-error, and invalid-coordinate states.
- Clearly label community-maintained OSM results as unverified; do not invent Jamaat times or claim official verification.
- Respect tile/provider attribution, usage policies, caching rules, and rate limits.

Acceptance: map pins match the returned coordinates, selecting a pin opens its details, and the feature remains usable with manual location.

## 4. Complete Dua catalogue
- Move supplications out of UI conditionals into a structured, versioned content catalogue.
- Each entry must include a stable ID, occasion/category, Arabic text, transliteration, English meaning, Hindi meaning, Urdu meaning, source collection/reference, source URL, and review status.
- Add common daily categories: morning/evening adhkar, waking/sleeping, entering/leaving home, mosque, bathroom, eating/drinking, travel, rain, distress, gratitude, and after Salah.
- Include authentic source references and distinguish Qur'anic duas from hadith narrations.
- Do not mark an entry as reviewed until its Arabic, diacritics, transliteration, translation, context, and reference are checked by a qualified reviewer.
- Preserve variants where reliable narrations differ; do not silently merge wordings.

Acceptance: every published entry has traceable references and completed language fields; unreviewed entries remain hidden from production users.

## 5. Reviewed Salah, Wudu and Janazah guides
- Build separate, illustrated step-by-step guides for Wudu, the five daily prayers, and Janazah.
- State the selected madhhab/school context and explain material differences without presenting one school as universal.
- Distinguish obligatory, Sunnah, recommended, and optional actions.
- Include evidence references and a reviewer/version/date for each guide.
- Janazah must be a dedicated guide, not a rakat-based Salah template; cover the relevant variations and gender-specific supplication wording only after review.
- Add accessibility support: readable text, audio-ready narration, and clear step progression.

Acceptance: each guide passes review by a qualified scholar familiar with the relevant school(s), and content changes are versioned.

## 6. Full English, Hindi and Urdu coverage
- Centralize all user-facing strings; no visible screen text should be hard-coded inside feature composables.
- Complete translations for navigation, buttons, errors, permissions, settings, notifications, accessibility labels, and content metadata.
- Use native Urdu right-to-left layout and verify punctuation, numerals, mixed Arabic/Urdu strings, and alignment.
- Add locale-aware date/time/number formatting and avoid concatenating translated fragments.
- Provide a translation completeness report and native-language review before release.
- Do not silently fall back to English for a supposedly complete Hindi or Urdu release; make missing translations detectable in tests.

Acceptance: automated checks find no missing keys, and native Hindi/Urdu reviewers approve every production string.

## Recommended delivery sequence
1. Shared prayer-time state and countdown, with unit tests for date/time rollover.
2. Android notification scheduling and permission flows; then iOS notification scheduling with platform-specific behavior.
3. Prayer history persistence and correction flows.
4. Embedded map and pin selection.
5. Versioned Dua catalogue and content-review workflow.
6. Scholar-reviewed Salah, Wudu and Janazah guides.
7. Complete Hindi/Urdu localization and native-language QA across every screen.

## Current implementation boundaries to preserve
- Existing AlAdhan prayer calculations are estimates, not Masjid Jamaat schedules.
- Existing nearby Masjid results come from community-maintained OpenStreetMap data and are not verified.
- Existing Dua entries are a starter set; Janazah wording currently shown is only an excerpt.
- Existing Salah/Wudu/Janazah screens are not complete scholarly guides.
- Existing Hindi/Urdu support is partial, not full application localization.
- Do not represent any item in this roadmap as shipped until code, platform behavior, tests, and content review are complete.

## Customer app onboarding and account integration — 28 December 2026

- Added a first-run QALBORA splash and three-step welcome flow, with a guest path and persisted onboarding completion.
- Added an account-entry screen from Settings. The email/password form is intentionally non-submitting until the managed Supabase project URL and public client key are supplied and the auth client is wired; credentials are not stored or transmitted by this placeholder.
- Removed the duplicate prayer-notification controls from Settings; notification controls remain in the Prayer experience.
- Added Qibla as a direct Ibaadaat feature, independent of whether a live compass sensor is detected. Sensor availability is still handled inside the Qibla screen.
- Persisted the last opened Quran Surah locally and surfaced it in Progress.
- Not implemented yet: live sign-up/sign-in, secure token/session storage, logout, cloud sync, Ayah-level reading position, Qaida lesson completion records, and account-backed progress. The backend repository currently documents itself as a foundation: managed identity configuration is placeholder-only and JWT verification/API persistence are not deployed.
- No Android or iOS build has been verified for this delivery.
