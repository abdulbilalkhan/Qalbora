# Qalbora End-to-End Delivery Checklist

## Confirmed decisions
- Hosting: low-cost/free-tier-first for development and staging. Production reliability, backups and security take priority over a zero-cost target.
- Launch: global. Production region and local compliance reviews must follow actual user distribution and applicable laws.
- Authentication: managed identity provider. Supabase Auth is the initial integration candidate; no project, tenant, MFA policy or secrets are configured yet.
- DevOps: no separate repository. CI, deployment workflows, environment templates and infrastructure definitions remain in the four product repositories.
- Boundaries: Qalbora customer app, Qalbora-Admin, Qalbora-Backend and Qalbora-Database. Only the backend connects to PostgreSQL.

## Customer app
- [ ] Complete Android/iOS/web navigation, responsive layouts, localization, RTL and accessibility.
- [ ] Implement prayer calculations with validated test vectors and explicit method/madhhab controls.
- [ ] Implement manual location and consent-based location lookup.
- [ ] Implement prayer reminders, DST/time-zone changes, reboot rescheduling and exact-alarm fallback.
- [ ] Implement Qibla with calibration guidance and sensor fallback.
- [ ] Implement Quran reader/search, translations, reciters, streaming/download, bookmarks and progress.
- [ ] Implement Tasbih, Duas/Azkar, 99 Names, Hijri/Ramadan and fasting tools.
- [ ] Implement nearby Masjid discovery and verified Jamaat schedules with source/effective-date labels.
- [ ] Implement offline cache, sync conflict handling, data export and deletion.
- [ ] Add analytics only after privacy review and consent where required.

## Admin app
- [ ] Complete KMP iOS and Web application entry points and responsive navigation.
- [ ] Add managed sign-in, MFA, session expiry/revocation and secure token storage.
- [ ] Add backend-authorized role and organization/masjid scoping.
- [ ] Add Masjid onboarding, evidence upload and verification queues.
- [ ] Add schedule editor, preview, submit/review/approve/publish and rollback.
- [ ] Add content source/license/attribution review and publication workflows.
- [ ] Add campaign scheduling, preview and delivery reporting.
- [ ] Add audit search/export and privileged role management.
- [ ] Enforce separation of duties and prevent self-approval for high-impact actions.

## Backend
- [ ] Implement managed-provider JWT/JWKS verification and negative tests.
- [ ] Implement database-backed RBAC and tenant/resource authorization on every protected route.
- [ ] Publish OpenAPI and client contract tests.
- [ ] Implement customer and admin API resource groups.
- [ ] Add validation, pagination, idempotency, rate limits and consistent error responses.
- [ ] Add PostgreSQL repositories, connection pooling and transactions.
- [ ] Add object storage with short-lived URLs and content checks.
- [ ] Add push providers and outbox/retry/dead-letter handling.
- [ ] Add audit trail, logs, metrics, tracing and alerts.
- [ ] Add export, correction, deletion/anonymization and retention workflows.

## Database
- [x] Add initial core schema for users, masjids, schedules, content, moderation and audit.
- [x] Add schema for Quran catalogue, bookmarks/progress, Tasbih, Ramadan/moon-sighting and notification delivery.
- [ ] Add audio catalogue validation, content download records and publication rollback metadata.
- [ ] Add retention/deletion policies, measured indexes and concurrency tests.
- [ ] Configure encryption, backups, PITR and tested restore drills.

## Platform and release
- [ ] Select production region/provider based on global traffic, data residency and legal requirements.
- [ ] Add dev/staging/production environments, least-privilege IAM and managed secrets.
- [ ] Add deployment workflows, dependency/container scanning, TLS and rate limiting.
- [ ] Add migration deploy/rollback strategy (expand-migrate-contract).
- [ ] Add staging E2E smoke tests and synthetic test data.
- [ ] Configure DNS, ingress/API gateway, CDN and object storage.
- [ ] Add uptime monitoring, SLOs, alerting, incident response and disaster recovery.
- [ ] Configure Play Console, App Store Connect, signing, privacy labels/data safety and release automation.
- [ ] Complete accessibility, localization, performance, battery, offline, security and penetration tests.
- [ ] Complete religious-content licensing and global privacy/consumer/legal review.

## Acceptance gates
- All four repositories' CI checks pass.
- Customer, admin, backend and database pass staging integration tests.
- Auth negative tests and tenant-isolation tests pass.
- Migrations apply from an empty database and upgrade safely.
- Prayer calculations and religious content have provenance and independent review.
- Backup restoration is rehearsed.
- No production secrets or personal data are committed to Git.
- Store/web release, support and incident ownership are approved.

## Current status
The repositories contain foundations and integration contracts, not a complete production product. A passing CI run validates only the tasks in that workflow; unchecked items remain open until implemented and evidenced.
