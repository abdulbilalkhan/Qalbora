# Qalbora End-to-End Delivery Checklist

This checklist is the source of truth for work required before a public production launch. The repositories currently contain foundations, not a complete integrated product.

## Product decisions still required
- [ ] Confirm supported countries for launch and initial language order (English, Arabic, Urdu, Hindi, Bengali proposed).
- [ ] Select prayer calculation profiles and trusted local religious review process for each launch region.
- [ ] Decide how users choose Asr madhhab and how verified local Jamaat times are sourced.
- [ ] Confirm which Quran text/translation/audio datasets are licensed for display, streaming and offline downloads.
- [ ] Confirm whether user accounts are mandatory or guest mode is supported.
- [ ] Approve privacy policy, terms, content policy, retention schedule and support contact.
- [ ] Define accessibility, supported OS/browser versions and minimum device requirements.

## Customer app (Qalbora)
- [ ] Complete shared navigation, responsive layouts, localization and RTL.
- [ ] Implement prayer calculations with validated reference test vectors and explicit method/madhhab selection.
- [ ] Implement manual location and consent-based location lookup.
- [ ] Implement prayer reminders, notification channels, DST/time-zone changes, reboot rescheduling and exact-alarm fallback.
- [ ] Implement Qibla with sensor calibration guidance and device capability fallback.
- [ ] Implement Quran reader, search, translation selection, reciter catalogue, streaming/download, bookmarks and reading progress.
- [ ] Implement Tasbih, Duas/Azkar, 99 Names, Hijri/Ramadan calendar and fasting tools.
- [ ] Implement nearby Masjid discovery and verified Jamaat schedule display with source/effective-date labels.
- [ ] Implement offline-first cache, sync conflict handling and user data export/deletion.
- [ ] Add analytics only with privacy review and consent where required.

## Admin app (Qalbora-Admin)
- [ ] Complete KMP iOS and Web application entry points and responsive admin navigation.
- [ ] Add sign-in, MFA step-up, session expiry/revocation and secure token storage.
- [ ] Add role-aware organization/masjid scoping and permission-denied states.
- [ ] Add Masjid onboarding, document/evidence upload and verification queues.
- [ ] Add schedule editor, preview, submit/review/approve/publish and rollback.
- [ ] Add religious content source/license/attribution review and publication workflow.
- [ ] Add campaign scheduling, audience selection, preview and delivery reporting.
- [ ] Add audit search/export and privileged role management.
- [ ] Enforce separation of duties; prevent self-approval for high-impact actions.

## Backend (Qalbora-Backend)
- [ ] Select and configure identity provider; implement OIDC/OAuth2, JWT verification, refresh rotation and revocation.
- [ ] Implement server-side RBAC and tenant/resource authorization for every protected endpoint.
- [ ] Publish OpenAPI contract and API compatibility tests.
- [ ] Implement all customer and admin API resource groups.
- [ ] Add validation, pagination, idempotency, rate limits, abuse prevention and consistent error format.
- [ ] Add PostgreSQL repositories, connection pooling and transaction boundaries.
- [ ] Add object storage integration with short-lived upload/download URLs and malware/content checks.
- [ ] Add push provider integration (FCM/APNs/Web Push) and delivery outbox/retry/dead-letter handling.
- [ ] Add email/SMS provider only if required, with verified sender and abuse controls.
- [ ] Add audit trail, structured logs, metrics, distributed tracing and alerting.
- [ ] Add privacy workflows: export, correction, deletion/anonymization and retention enforcement.

## Database (Qalbora-Database)
- [ ] Extend schema for Quran surah/ayah/editions, reciters, media assets and licensed catalogue versions.
- [ ] Add bookmarks, reading progress, downloads, tasbih and user settings.
- [ ] Add Ramadan calculation versions and separately sourced moon-sighting confirmations.
- [ ] Add notification outbox, delivery attempts, device-token lifecycle and idempotency keys.
- [ ] Add content publication versioning, moderation evidence and append-only audit protection.
- [ ] Add indexes from measured query plans, constraints and concurrency tests.
- [ ] Define PII classification, retention and deletion strategy.
- [ ] Configure encryption, automated backups, PITR and tested restore drills.

## Platform, infrastructure and release engineering
- [ ] Choose hosting region/provider and deployment topology; keep database private to backend.
- [ ] Add infrastructure-as-code, separate dev/staging/production environments and least-privilege IAM.
- [ ] Add managed secrets, key rotation, TLS, WAF/rate limiting and dependency/container scanning.
- [ ] Add database migration deploy/rollback strategy (expand-migrate-contract).
- [ ] Add staging environment with synthetic test data and end-to-end smoke tests.
- [ ] Configure domain/DNS, API gateway/ingress, CDN and object storage.
- [ ] Add uptime monitoring, SLOs, alert routing, incident response and disaster recovery.
- [ ] Configure Play Console, App Store Connect, signing keys, privacy labels/data safety and release automation.
- [ ] Run accessibility, localization, performance, battery, offline, security and penetration testing.
- [ ] Complete legal review for Quran/Hadith content licenses, privacy, consumer disclosures and applicable regional laws.

## Launch acceptance gates
- All three repositories' CI checks pass on pull requests.
- Customer app, admin app and backend are integrated against staging.
- Database migrations are validated from an empty database and upgrade path.
- AuthN/AuthZ and tenant isolation have automated negative tests.
- Prayer time and religious content outputs have documented provenance and independent review.
- Backups have been restored successfully in a rehearsal.
- No production secrets or personal data exist in Git history.
- Store review assets, privacy disclosures, support and incident ownership are ready.

## Current status
The initial repositories and starter code have been created. The checkboxes above are intentionally open until the implementation and evidence exist. CI runs are being used to validate the initial foundations; passing CI alone does not mean the product is production-ready.
