package com.qalbora.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.meriibadat.auth.QalboraSupabaseClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Registers this Android installation's FCM token against the authenticated Qalbora account.
 * The API base URL is supplied with -PQALBORA_BACKEND_BASE_URL=https://... at build time.
 */
object QalboraPushTokenRegistrar {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private const val PREFS = "qalbora_push"
    private const val DEVICE_ID_KEY = "installation_id"

    fun register(context: Context, token: String) {
        val appContext = context.applicationContext
        if (!hasNotificationPermission(appContext)) return

        val baseUrl = runCatching {
            appContext.getString(R.string.qalbora_backend_base_url).trim().trimEnd('/')
        }.getOrDefault("")
        if (!baseUrl.startsWith("https://")) return

        scope.launch {
            val accessToken = runCatching {
                QalboraSupabaseClient.instance.auth.currentSessionOrNull()?.accessToken
            }.getOrNull()?.takeIf(String::isNotBlank) ?: return@launch

            val preferences = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val deviceId = preferences.getString(DEVICE_ID_KEY, null)
                ?: UUID.randomUUID().toString().also {
                    preferences.edit().putString(DEVICE_ID_KEY, it).apply()
                }

            val payload = JSONObject()
                .put("platform", "ANDROID")
                .put("deviceId", deviceId)
                .put("token", token)
                .put("permissionGranted", true)
                .put("appVersion", appContext.packageManager
                    .getPackageInfo(appContext.packageName, 0).versionName ?: "unknown")
                .put("platformVersion", Build.VERSION.RELEASE ?: "unknown")

            runCatching {
                val connection = (URL("$baseUrl/api/v1/me/device-tokens").openConnection() as HttpURLConnection)
                try {
                    connection.requestMethod = "POST"
                    connection.connectTimeout = 15_000
                    connection.readTimeout = 15_000
                    connection.doOutput = true
                    connection.setRequestProperty("Authorization", "Bearer $accessToken")
                    connection.setRequestProperty("Content-Type", "application/json")
                    connection.setRequestProperty("Accept", "application/json")
                    connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                    connection.responseCode
                } finally {
                    connection.disconnect()
                }
            }
        }
    }

    private fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
}
