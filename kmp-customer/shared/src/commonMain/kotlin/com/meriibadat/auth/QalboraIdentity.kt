package com.meriibadat.auth

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.createSupabaseClient

/**
 * Creates the QALBORA Supabase client.
 *
 * Callers must supply a platform-backed SessionManager before enabling persistent
 * sign-in in a shipped app. Never pass a service-role key to this client.
 */
object QalboraIdentity {
    fun createClient(
        projectUrl: String,
        publishableKey: String,
        sessionManager: SessionManager
    ) = createSupabaseClient(
        supabaseUrl = projectUrl,
        supabaseKey = publishableKey
    ) {
        install(Auth) {
            flowType = FlowType.PKCE
            this.sessionManager = sessionManager
            autoLoadFromStorage = true
            autoSaveToStorage = true
            alwaysAutoRefresh = true
        }
    }
}
