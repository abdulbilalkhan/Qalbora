package com.meriibadat.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.postgrest.Postgrest

/**
 * A single client shared by the KMP UI, authentication and account progress repositories.
 * The public publishable key is safe for clients; table access is protected by RLS.
 */
object QalboraSupabaseClient {
    val instance: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = QalboraSupabaseConfig.PROJECT_URL,
            supabaseKey = QalboraSupabaseConfig.PUBLISHABLE_KEY
        ) {
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = QalboraSupabaseConfig.AUTH_REDIRECT_SCHEME
                host = QalboraSupabaseConfig.AUTH_REDIRECT_HOST
                sessionManager = createPlatformSessionManager()
            }
            install(Postgrest)
        }
    }
}
