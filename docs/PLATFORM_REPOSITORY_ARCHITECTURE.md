# Qalbora Platform Repository Plan

This document defines the repository boundaries for the Qalbora product family. The customer app and administration app are separate clients. Both communicate with the backend over versioned HTTPS APIs. Neither client connects directly to PostgreSQL.

## Repositories

| Repository | Responsibility | Technology |
|---|---|---|
| `Qalbora` | Customer-facing faith companion | Kotlin Multiplatform, Compose Multiplatform; Android, iOS, Web |
| `Qalbora-Admin` | Staff, masjid and scholar administration client | Kotlin Multiplatform, Compose Multiplatform; Android, iOS, Web |
| `Qalbora-Backend` | Public API, authentication, authorization, business rules, moderation and notifications | Kotlin/JVM, Ktor, coroutines, kotlinx.serialization |
| `Qalbora-Database` | PostgreSQL schema, versioned migrations, seed/reference data and operational database docs | PostgreSQL SQL migrations; Flyway-compatible layout |

The backend is a server application, not a mobile KMP app. Keep the database schema and migrations in their own repository, and have backend CI validate migrations against a disposable PostgreSQL instance.

## System boundaries

- Customer app: reads published content and schedules; writes personal preferences, bookmarks, reading progress and user-submitted reports.
- Admin app: manages authenticated staff workflows; submits, reviews, approves and publishes masjid schedules and curated content according to role.
- Backend: validates every request, enforces authorization on the server, applies business rules, records audit events and exposes only approved public data to customer clients.
- Database: private network access from backend services only. Never embed database credentials or direct database connectivity in either app.
- Media/audio storage: object storage behind backend-issued, short-lived URLs; verify content licenses and attribution before publication.

## Backend modules

Suggested modules:
- `auth`: OIDC/OAuth2 integration, access/refresh token lifecycle, session revocation and MFA policy for privileged accounts.
- `identity`: users, organizations, masjids, scholars and staff memberships.
- `authorization`: server-enforced RBAC and resource-scoped permissions.
- `prayer`: calculation profiles and user preferences; calculated prayer starts remain distinct from verified jamaat schedules.
- `masjids`: discovery, profiles, location metadata and verification state.
- `content`: Quran metadata, translations, reciters, duas, hadith and attribution/license records.
- `ramadan`: calculated calendar data kept distinct from local moon-sighting confirmation.
- `moderation`: draft, submitted, approved, rejected and published workflow states.
- `notifications`: opt-in push delivery and campaign audit.
- `audit`: append-only records for privileged changes and publication actions.

## Admin roles and workflow

Start with least-privilege roles:
- Platform Owner: platform configuration and role assignment.
- Platform Admin: operational administration, without unrestricted secret access.
- Content Editor: create and edit drafts.
- Religious Reviewer: review source, attribution and religious content.
- Masjid Manager: manage only assigned masjid profile and jamaat submissions.
- Publisher: publish approved content and schedules.
- Read-only Auditor: inspect audit history and approval evidence.

A submitter must not approve their own high-impact submission. Record actor, resource, action, timestamp, before/after reference and review rationale. Apply authorization on every backend endpoint; hiding UI controls is not authorization.

## API conventions

- Version the public API under `/api/v1`.
- Use HTTPS only; reject cleartext traffic in mobile clients.
- Publish an OpenAPI contract and generate/validate client DTOs from it where practical.
- Use stable IDs, ISO-8601 timestamps, explicit time zones and pagination.
- Return explicit source and verification metadata for religious schedules and content.
- Do not return unapproved admin records to customer endpoints.
- Make write endpoints idempotent where retries are expected.
- Rate-limit authentication, search, public reads and privileged mutations separately.

Initial resource groups:
- `/auth/*`, `/me/*`, `/prayer-profiles/*`, `/prayer-schedules/*`
- `/masjids/*`, `/quran/*`, `/reciters/*`, `/duas/*`, `/hadith/*`
- `/ramadan/*`, `/hijri-calendar/*`, `/notifications/*`
- `/admin/*` for privileged operations, protected by scoped RBAC and audit logging.

## Database design principles

Use PostgreSQL with migrations as the only schema-change path. Keep migrations immutable after release. Suggested initial domains:
- identity, organizations, memberships, roles and permissions
- masjids, masjid_verifications and masjid_staff
- prayer_calculation_profiles, user_prayer_preferences and jamaat_schedule_versions
- content_items, content_sources, licenses, translations and reciter_catalogue
- ramadan_calendar_entries and moon_sighting_confirmations
- moderation_submissions, approvals, publication_versions and audit_events
- notification_preferences, delivery_jobs and device_tokens

Store UTC instants plus the relevant IANA time-zone identifier where local wall-clock meaning matters. Do not store a single ambiguous local timestamp for recurring prayer schedules. Use foreign keys, unique constraints, indexes and explicit status enums/check constraints. Never store raw passwords; store only secure password hashes if an external identity provider is not used.

## KMP client rules

Both client repositories use shared Kotlin domain and networking code where it is appropriate, but keep platform-specific permission, notification, secure-storage and background-work adapters in platform source sets.

Targets:
- Android application
- iOS application/framework
- Web via Kotlin/Wasm and a supported browser runtime

Admin screens must adapt to phone, tablet and desktop widths. Admin operations remain available only after server authorization; platform biometrics can be an additional local unlock, not a replacement for server authentication.

## Privacy, permissions and compliance

- Ask for coarse/fine location only when the user invokes a location-dependent feature; offer manual location entry.
- Ask for notification permission only when the user enables reminders or campaigns that they receive.
- Request exact-alarm special access only if the user enables precise local prayer alerts; gracefully fall back when unavailable.
- Use app-private storage and the Storage Access Framework for user-selected files. Do not request broad storage access.
- Do not request camera, microphone, contacts or background location unless a separately approved feature truly requires it.
- Store secrets in server-side secret management; never commit API keys, signing keys, service-account files or database credentials.
- Minimize personal data, define retention/deletion workflows, publish privacy disclosures and complete applicable Play Store/App Store data-safety declarations.
- Use TLS certificate validation; never add permissive trust managers or cleartext exceptions.

## Delivery and release gates

Each repository should have independent CI:
1. Formatting and static analysis.
2. Unit tests and architecture checks.
3. Dependency and secret scanning.
4. Build for supported targets (Android/iOS/Web for both clients; server tests for backend).
5. Database migration validation and rollback/restore rehearsal.
6. API contract compatibility checks.
7. Security checks for authentication, authorization and admin audit behavior.

Do not publish a customer app release until the backend API and database migration are deployed compatibly. Do not deploy a migration that is destructive to the currently deployed backend version; use expand-migrate-contract changes.

## Initial implementation sequence

1. Stabilize the customer KMP build and shared domain contracts.
2. Create the database repository with initial PostgreSQL migrations and ERD.
3. Create the Ktor backend with health, auth integration, RBAC, OpenAPI and audit foundation.
4. Create the KMP admin client with login, role-aware navigation and masjid/content submission workflows.
5. Connect the customer app only to published, approved API resources.
6. Add operational deployment, observability, backups, disaster recovery and store compliance evidence.
