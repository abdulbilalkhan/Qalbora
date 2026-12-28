package com.meriibadat.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email

/**
 * Email/password authentication operations for QALBORA.
 *
 * The client must be constructed with a platform-backed SessionManager
 * (Android Keystore-encrypted storage / iOS Keychain) before production use.
 */
class QalboraAuthRepository(private val client: SupabaseClient) {
    suspend fun signIn(email: String, password: String): AuthResult = runCatching {
        requireValidCredentials(email, password)
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
        AuthResult.SignedIn(client.auth.currentUserOrNull()?.email ?: email.trim())
    }.getOrElse { AuthResult.Failed(userMessage(it)) }

    suspend fun signUp(email: String, password: String): AuthResult = runCatching {
        requireValidCredentials(email, password)
        client.auth.signUpWith(Email, redirectUrl = QalboraSupabaseConfig.AUTH_REDIRECT_URL) {
            this.email = email.trim()
            this.password = password
        }
        val currentEmail = client.auth.currentUserOrNull()?.email
        if (currentEmail != null) AuthResult.SignedIn(currentEmail)
        else AuthResult.EmailConfirmationRequired(email.trim())
    }.getOrElse { AuthResult.Failed(userMessage(it)) }

    suspend fun sendPasswordReset(email: String): AuthResult = runCatching {
        require(email.trim().contains("@")) { "Enter a valid email address." }
        client.auth.resetPasswordForEmail(email.trim(), redirectUrl = QalboraSupabaseConfig.AUTH_REDIRECT_URL)
        AuthResult.PasswordResetSent(email.trim())
    }.getOrElse { AuthResult.Failed(userMessage(it)) }

    suspend fun updatePassword(newPassword: String): AuthResult = runCatching {
        require(newPassword.length >= 8) { "Password must contain at least 8 characters." }
        client.auth.updateUser { password = newPassword }
        AuthResult.PasswordUpdated
    }.getOrElse { AuthResult.Failed(userMessage(it)) }

    suspend fun updatePassword(newPassword: String): AuthResult = runCatching {
        require(newPassword.length >= 8) { "Password must contain at least 8 characters." }
        client.auth.updateUser { password = newPassword }
        AuthResult.PasswordUpdated
    }.getOrElse { AuthResult.Failed(userMessage(it)) }

    suspend fun signOut(): AuthResult = runCatching {
        client.auth.signOut()
        AuthResult.SignedOut
    }.getOrElse { AuthResult.Failed(userMessage(it)) }

    fun signedInEmail(): String? = client.auth.currentUserOrNull()?.email

    private fun requireValidCredentials(email: String, password: String) {
        require(email.trim().contains("@") && email.trim().contains(".")) {
            "Enter a valid email address."
        }
        require(password.length >= 8) { "Password must contain at least 8 characters." }
    }

    private fun userMessage(error: Throwable): String =
        error.message?.takeIf { it.isNotBlank() } ?: "Authentication failed. Please try again."
}

sealed interface AuthResult {
    data class SignedIn(val email: String) : AuthResult
    data class EmailConfirmationRequired(val email: String) : AuthResult
    data class PasswordResetSent(val email: String) : AuthResult
    data object PasswordUpdated : AuthResult
    data object PasswordUpdated : AuthResult
    data object SignedOut : AuthResult
    data class Failed(val message: String) : AuthResult
}
