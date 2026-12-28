package com.meriibadat.auth

import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.auth.SessionManager

// Desktop development target only. Production mobile builds use Android Keystore or iOS Keychain.
actual fun createPlatformSessionManager(): SessionManager = MemorySessionManager()
