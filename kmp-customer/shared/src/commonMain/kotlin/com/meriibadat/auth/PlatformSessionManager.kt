package com.meriibadat.auth

import io.github.jan.supabase.auth.SessionManager

/**
 * Platform implementation: Android encrypts the serialized Supabase session
 * with an AES-GCM key protected by Android Keystore; Apple platforms store it
 * as a Keychain generic-password item.
 */
expect fun createPlatformSessionManager(): SessionManager
