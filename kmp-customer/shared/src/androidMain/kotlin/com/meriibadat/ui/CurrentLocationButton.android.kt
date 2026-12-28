package com.meriibadat.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun CurrentLocationButton(
    refreshKey: Int,
    onLocation: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Refresh current location") }
    val manager = remember { context.getSystemService(LocationManager::class.java) }

    fun requestFreshLocation() {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine) {
            (context as? Activity)?.requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 7102
            )
            status = "Allow precise location, then tap refresh again"
            return
        }
        val providers = manager.getProviders(true).filter {
            it == LocationManager.GPS_PROVIDER || it == LocationManager.NETWORK_PROVIDER
        }
        if (providers.isEmpty()) {
            status = "Turn on device location services"
            return
        }
        status = "Getting a fresh GPS fix…"
        var finished = false
        lateinit var listener: LocationListener
        val handler = Handler(Looper.getMainLooper())
        fun finish(message: String) {
            if (finished) return
            finished = true
            runCatching { manager.removeUpdates(listener) }
            handler.removeCallbacksAndMessages(null)
            status = message
        }
        listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val ageMs = (android.os.SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / 1_000_000
                if (ageMs in 0..15_000 && location.hasAccuracy() && location.accuracy <= 1000f) {
                    finish("Location updated")
                    onLocation(location.latitude, location.longitude)
                } else {
                    status = "Waiting for fresh, accurate GPS…"
                }
            }
            @Deprecated("Deprecated by Android")
            override fun onStatusChanged(provider: String?, statusCode: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
        runCatching {
            providers.forEach { manager.requestLocationUpdates(it, 1000L, 0f, listener, Looper.getMainLooper()) }
            handler.postDelayed({ finish("Couldn't get a fresh location within 1 km. Move outdoors and retry.") }, 30000L)
        }.onFailure { finish("Unable to access GPS. Check precise-location permission.") }
    }

    LaunchedEffect(refreshKey) {
        if (refreshKey > 0) requestFreshLocation()
    }

    Button(onClick = {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine) {
            (context as? Activity)?.requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 7102
            )
            status = "Allow precise location, then refresh again"
        } else requestFreshLocation()
    }) { Text(status) }
}
