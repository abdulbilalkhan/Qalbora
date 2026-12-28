# QALBORA authentication setup

## Redirect URL
Register `com.qalbora.app://auth-callback` in Supabase Dashboard → Authentication → URL Configuration → Redirect URLs.

## Email templates
Use the Supabase confirmation and recovery templates so PKCE codes return to the registered mobile redirect. Never log passwords, tokens, PKCE codes or full callback URLs.

## Progress schema
Apply `supabase/migrations/202612280001_qalbora_private_learning_progress.sql` before enabling cloud sync. RLS scopes all progress rows to `auth.uid()`.

## iOS host application
The repository contains the shared KMP framework and UIViewController factory, but no complete Xcode application target or Swift AppDelegate. The consuming Xcode host must register `com.qalbora.app` under URL Types and forward incoming URLs to the exported Kotlin callback handler.

## Security
- Use only the publishable key in mobile clients.
- Android session payloads use AES-GCM with a key generated in Android Keystore.
- iOS session payloads are stored as Keychain generic-password items.
- Keep RLS enabled; never add a service-role key to the app.
