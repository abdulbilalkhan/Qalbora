# Supabase Auth client setup

QALBORA uses the stable Supabase Kotlin SDK 3.9.0 Auth module and PKCE flow. The shared `QalboraAuthRepository` now exposes email/password sign-in, email/password registration, password-reset email, sign-out and current-user lookup. The newer 4.0.0 SDK line is currently alpha, so this project stays on the stable 3.x line until a production migration is reviewed.

## Values required from the Supabase project
- Project URL, for example https://your-project-ref.supabase.co
- Publishable key (or legacy anon key during migration)

The publishable/anon key is a client key and must still be protected by strict Row Level Security if any direct Supabase data feature is ever enabled. QALBORA clients must use the QALBORA backend for product data. Never place a service-role/secret key in Android, iOS, Web, app resources, source control or CI artifacts.

## Auth settings to configure
- Enable the required sign-in methods (email OTP/magic link and approved OAuth providers).
- Configure PKCE and the exact Android/iOS deep-link and Web callback URLs.
- Add only the production/staging callback URLs to the Supabase redirect allow-list.
- Configure email templates, sender domain, rate limits and anti-abuse controls.
- Require MFA for admin privileged roles and verify MFA assurance server-side.
- Configure an asymmetric JWT signing key (ES256 or RS256) and keep issuer, JWKS URL and audience consistent with backend environment variables.

## Secure session storage
`QalboraIdentity.createClient` now requires an explicit `SessionManager`, enables automatic session load/save and token refresh, and keeps PKCE enabled. Do not pass `MemorySessionManager` or the default settings-backed manager for production accounts.

The Android Keystore-encrypted and iOS Keychain-backed `SessionManager` implementations, app-level client wiring, login/registration UI wiring, callback handling and end-to-end tests are still release blockers. Until those are complete, the new repository is an integration layer and is not a production-ready login feature.

Before production release, implement platform-backed session persistence: Android Keystore-backed encrypted storage, iOS Keychain and appropriately protected Web storage with a short session lifetime and refresh controls. Do not log access/refresh tokens. Do not copy refresh tokens into ordinary preferences or app analytics. Add sign-out, token revocation, expiry and lost-device handling tests.

## Backend environment variables
- SUPABASE_ISSUER
- SUPABASE_JWKS_URL
- SUPABASE_AUDIENCE=authenticated

The backend currently verifies asymmetric RS256/ES256 JWTs against cached JWKS and protects the /api/v1/me route. Database-backed user provisioning, role/tenant authorization, MFA assurance checks and full endpoint protection remain implementation tasks. The backend returns not-ready until its real database dependency probe is wired.

## Deployment gates
Create separate Supabase projects for development, staging and production. Configure secrets in GitHub Environments/hosting secret manager, not in the repository. Never share a development signing key with production.

## Private learning-progress schema

The first database migration is at `supabase/migrations/202612280001_qalbora_private_learning_progress.sql`. Apply it to the intended Supabase project using the Supabase CLI or SQL editor after reviewing the target project. It creates:
- `profiles`, keyed to `auth.users`
- `quran_reading_progress`, unique per user and surah
- `qaida_lesson_progress`, unique per user and lesson

RLS is enabled on all three tables. Authenticated users can read and mutate only rows whose owner matches `auth.uid()`; anonymous access is not granted. The migration does not create privileged roles, service-role access, or broad admin bypasses. Do not treat applying this schema alone as enabling client sync: the app still needs authenticated session lifecycle, secure platform persistence, repository operations, conflict handling, and integration tests before cloud progress is enabled.


## Current implementation boundary

- Implemented in this branch: shared Supabase client configuration contract and email/password auth repository operations.
- Not yet implemented: Android Keystore + encrypted app-private persistence, iOS Keychain persistence, app startup restoration, onboarding/settings UI integration, password reset deep-link completion, and cloud progress synchronization.
- The app must not display a successful authenticated state until `Auth.sessionStatus` confirms a valid session. Registration may require email confirmation depending on the Supabase project's Auth settings.
