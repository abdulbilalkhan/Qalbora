package com.meriibadat.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun CurrentLocationButton(onLocation: (Double, Double) -> Unit) {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Use my current location") }
    Button(onClick = {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) {
            (context as? Activity)?.requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 7102
            )
            status = "Allow location permission, then tap again"
        } else {
            val manager = context.getSystemService(LocationManager::class.java)
            val provider = when {
                fine && manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                else -> null
            }
            if (provider == null) {
                status = "Turn on device location services"
            } else {
                status = "Finding your location…"
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: android.location.Location) {
                        onLocation(location.latitude, location.longitude)
                        status = "Location updated"
                        manager.removeUpdates(this)
                    }
                    @Deprecated("Deprecated by Android")
                    override fun onStatusChanged(provider: String?, statusCode: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                runCatching {
                    manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                }.onFailure { status = "Unable to read location. Check permissions and GPS." }
            }
        }
    }) { Text(status) }
}
