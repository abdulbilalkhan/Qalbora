package com.meriibadat.auth

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.russhwolf.settings.Settings
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val KEY_ALIAS = "qalbora.supabase.session.aes"
private const val SESSION_KEY = "qalbora.supabase.session.encrypted"
private const val ANDROID_KEYSTORE = "AndroidKeyStore"

private val sessionJson = Json { encodeDefaults = true; ignoreUnknownKeys = true }

private class AndroidKeystoreSessionManager : SessionManager {
    private val settings = Settings()

    override suspend fun saveSession(session: UserSession) {
        val plain = sessionJson.encodeToString(session).encodeToByteArray()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(plain)
        val payload = cipher.iv + encrypted
        settings.putString(SESSION_KEY, Base64.encodeToString(payload, Base64.NO_WRAP))
        plain.fill(0)
        payload.fill(0)
    }

    override suspend fun loadSession(): UserSession {
        val encoded = settings.getStringOrNull(SESSION_KEY)
            ?: throw IllegalStateException("No saved Qalbora session")
        val payload = Base64.decode(encoded, Base64.NO_WRAP)
        require(payload.size > 12) { "Stored Qalbora session is invalid" }
        val iv = payload.copyOfRange(0, 12)
        val encrypted = payload.copyOfRange(12, payload.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        val plain = cipher.doFinal(encrypted)
        return try {
            sessionJson.decodeFromString<UserSession>(plain.decodeToString())
        } finally {
            plain.fill(0)
            payload.fill(0)
            encrypted.fill(0)
            iv.fill(0)
        }
    }

    override suspend fun deleteSession() {
        settings.remove(SESSION_KEY)
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }
}

actual fun createPlatformSessionManager(): SessionManager = AndroidKeystoreSessionManager()
