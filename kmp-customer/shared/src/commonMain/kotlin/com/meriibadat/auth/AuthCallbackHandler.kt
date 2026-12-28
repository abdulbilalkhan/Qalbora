package com.meriibadat.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth

/**
 * Exchange a PKCE code received by a custom URL handler. On Android, the
 * Supabase Android handleDeeplinks(Intent) extension should be used directly.
 */
suspend fun handleQalboraAuthCallback(client: SupabaseClient, callbackUrl: String) {
    require(callbackUrl.startsWith(QalboraSupabaseConfig.AUTH_REDIRECT_URL)) {
        "This link is not a Qalbora authentication callback."
    }
    val query = callbackUrl.substringAfter("?", "").substringBefore("#")
    val code = query.split("&").firstOrNull { it.startsWith("code=") }
        ?.substringAfter("code=")
        ?.replace("+", " ")
        ?: error("The authentication link does not contain a PKCE code.")
    client.auth.exchangeCodeForSession(code)
}
