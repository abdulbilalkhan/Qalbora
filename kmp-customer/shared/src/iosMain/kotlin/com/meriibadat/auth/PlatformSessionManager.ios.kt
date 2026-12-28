package com.meriibadat.auth

import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.CFBridgingRelease
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.NSData
import platform.Foundation.NSMutableDictionary
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr

private const val KEYCHAIN_SERVICE = "com.qalbora.supabase.auth"
private const val KEYCHAIN_ACCOUNT = "session.v1"
private val sessionJson = Json { encodeDefaults = true; ignoreUnknownKeys = true }

@OptIn(ExperimentalForeignApi::class)
private class IosKeychainSessionManager : SessionManager {
    override suspend fun saveSession(session: UserSession) {
        val bytes = sessionJson.encodeToString(session).encodeToByteArray()
        val data = bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong()) }
        val query = baseQuery()
        query.setObject(data, forKey = kSecValueData)
        val status = SecItemAdd(query as CFDictionaryRef, null)
        if (status.toInt() != errSecSuccess) {
            // Replace an existing item atomically after removing the previous value.
            SecItemDelete(baseQuery() as CFDictionaryRef)
            val retry = baseQuery()
            retry.setObject(data, forKey = kSecValueData)
            check(SecItemAdd(retry as CFDictionaryRef, null).toInt() == errSecSuccess) {
                "Unable to store the Qalbora session in iOS Keychain (OSStatus $status)"
            }
        }
        bytes.fill(0)
    }

    override suspend fun loadSession(): UserSession {
        val query = baseQuery()
        query.setObject(kCFBooleanTrue, forKey = kSecReturnData)
        query.setObject(kSecMatchLimitOne, forKey = kSecMatchLimit)
        val data = memScoped {
            val result = alloc<CFTypeRefVar>()
            val status = SecItemCopyMatching(query as CFDictionaryRef, result.ptr)
            check(status.toInt() == errSecSuccess) { "No saved Qalbora session in iOS Keychain (OSStatus $status)" }
            CFBridgingRelease(result.value) as NSData
        }
        val bytes = ByteArray(data.length.toInt())
        bytes.usePinned { data.bytes?.let { source -> platform.posix.memcpy(it.addressOf(0), source, data.length) } }
        return sessionJson.decodeFromString(bytes.decodeToString()).also { bytes.fill(0) }
    }

    override suspend fun deleteSession() {
        val status = SecItemDelete(baseQuery() as CFDictionaryRef)
        check(status.toInt() == errSecSuccess || status.toInt() == -25300) {
            "Unable to remove the Qalbora session from iOS Keychain (OSStatus $status)"
        }
    }

    private fun baseQuery() = NSMutableDictionary().apply {
        setObject(kSecClassGenericPassword, forKey = kSecClass)
        setObject(KEYCHAIN_SERVICE, forKey = kSecAttrService)
        setObject(KEYCHAIN_ACCOUNT, forKey = kSecAttrAccount)
    }
}

actual fun createPlatformSessionManager(): SessionManager = IosKeychainSessionManager()
