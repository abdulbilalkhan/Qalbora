package com.meriibadat.auth

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.createSupabaseClient

/**
 * Uses only the Supabase publishable/anon key. Never pass a service-role key here.
 * Platform redirect allow-lists and secure session persistence must be configured
 * for each shipped Android, iOS and Web target before enabling production sign-in.
 */
object QalboraIdentity {
    fun createClient(projectUrl: String, publishableKey: String) =
        createSupabaseClient(
            supabaseUrl = projectUrl,
            supabaseKey = publishableKey
        ) {
            install(Auth) {
                flowType = FlowType.PKCE
            }
        }
}
