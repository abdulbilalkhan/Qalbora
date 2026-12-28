package com.meriibadat.ui

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.Foundation.NSError
import platform.Foundation.NSObject
import platform.Foundation.timeIntervalSinceNow

@Composable
actual fun CurrentLocationButton(
    refreshKey: Int,
    onLocation: (Double, Double) -> Unit
) {
    var status by remember { mutableStateOf("Refresh current location") }
    val manager = remember { CLLocationManager() }
    val delegate = remember {
        object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                val location = didUpdateLocations.lastOrNull() as? CLLocation ?: return
                val fresh = kotlin.math.abs(location.timestamp.timeIntervalSinceNow) <= 15.0
                val accurate = location.horizontalAccuracy >= 0.0 && location.horizontalAccuracy <= 1000.0
                if (fresh && accurate) {
                    onLocation(location.coordinate.latitude, location.coordinate.longitude)
                    status = "Location updated"
                    manager.stopUpdatingLocation()
                } else {
                    status = "Waiting for fresh, accurate location…"
                    manager.startUpdatingLocation()
                }
            }
            override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
                status = "Unable to get location. Check Location Services and try again."
                manager.stopUpdatingLocation()
            }
            override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
                when (manager.authorizationStatus) {
                    kCLAuthorizationStatusAuthorizedAlways,
                    kCLAuthorizationStatusAuthorizedWhenInUse -> status = "Location access granted. Tap refresh to get a fresh fix."
                    kCLAuthorizationStatusNotDetermined -> status = "Allow location access"
                    else -> status = "Enable precise location in iOS Settings"
                }
            }
        }
    }
    fun requestLocation() {
        manager.delegate = delegate
        manager.desiredAccuracy = 1000.0
        manager.distanceFilter = 0.0
        status = "Finding a fresh location…"
        manager.requestLocation()
    }
    LaunchedEffect(refreshKey) {
        if (refreshKey > 0) {
            manager.delegate = delegate
            when (manager.authorizationStatus) {
                kCLAuthorizationStatusAuthorizedAlways,
                kCLAuthorizationStatusAuthorizedWhenInUse -> requestLocation()
                kCLAuthorizationStatusNotDetermined -> {
                    status = "Allow location access"
                    manager.requestWhenInUseAuthorization()
                }
                else -> status = "Enable precise location in iOS Settings"
            }
        }
    }
    OutlinedButton(onClick = {
        manager.delegate = delegate
        manager.desiredAccuracy = 1000.0
        manager.distanceFilter = 0.0
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusAuthorizedAlways,
            kCLAuthorizationStatusAuthorizedWhenInUse -> requestLocation()
            kCLAuthorizationStatusNotDetermined -> {
                status = "Allow location access"
                manager.requestWhenInUseAuthorization()
            }
            else -> status = "Enable precise location in iOS Settings"
        }
    }) { Text(status) }
}
