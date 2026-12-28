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
                status = "Finding an accurate location…"
                var finished = false
                lateinit var listener: LocationListener
                fun accept(location: Location) {
                    if (!finished && location.hasAccuracy() && location.accuracy <= 1000f) {
                        finished = true
                        manager.removeUpdates(listener)
                        onLocation(location.latitude, location.longitude)
                        status = "Location updated"
                    }
                }
                listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) = accept(location)
                    @Deprecated("Deprecated by Android")
                    override fun onStatusChanged(provider: String?, statusCode: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                runCatching {
                    manager.getLastKnownLocation(provider)?.let(::accept)
                    if (!finished) manager.requestLocationUpdates(provider, 1000L, 0f, listener, Looper.getMainLooper())
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (!finished) {
                            finished = true
                            manager.removeUpdates(listener)
                            status = "Could not get a location accurate within 1 km. Try again outdoors."
                        }
                    }, 20000L)
                }.onFailure {
                    manager.removeUpdates(listener)
                    status = "Unable to read location. Check permissions and GPS."
                }
            }
        }
    }) { Text(status) }
}
