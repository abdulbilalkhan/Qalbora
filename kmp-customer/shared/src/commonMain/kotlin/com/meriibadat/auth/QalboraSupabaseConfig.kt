package com.meriibadat.auth

/**
 * Public client configuration for the QALBORA Supabase project.
 *
 * The publishable key is designed for mobile clients. Database access must
 * remain protected by Row Level Security; never add a service-role key here.
 */
object QalboraSupabaseConfig {
    const val PROJECT_URL = "https://edpfsrquoggjyqfuprki.supabase.co"
    const val PUBLISHABLE_KEY = "sb_publishable_IB1zP46RCRmTnl_g9HBw0Q_HX-dLGSK"

    // Register this exact redirect URL in Supabase Auth URL Configuration.
    const val AUTH_REDIRECT_SCHEME = "com.qalbora.app"
    const val AUTH_REDIRECT_HOST = "auth-callback"
    const val AUTH_REDIRECT_URL = "$AUTH_REDIRECT_SCHEME://$AUTH_REDIRECT_HOST"
}
