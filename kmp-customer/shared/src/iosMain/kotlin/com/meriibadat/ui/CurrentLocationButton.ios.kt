package com.meriibadat.ui

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
actual fun CurrentLocationButton(onLocation: (Double, Double) -> Unit) {
    var status by remember { mutableStateOf("Use precise device location") }
    val manager = remember { CLLocationManager() }
    val delegate = remember {
        object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                val location = didUpdateLocations.lastOrNull() as? CLLocation ?: return
                if (location.horizontalAccuracy >= 0.0 && location.horizontalAccuracy <= 1000.0) {
                    onLocation(location.coordinate.latitude, location.coordinate.longitude)
                    status = "Location updated"
                    manager.stopUpdatingLocation()
                } else {
                    status = "Finding a location accurate within 1 km…"
                    manager.requestLocation()
                }
            }
            override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
                status = "Unable to get location. Check Location Services and try again."
                manager.stopUpdatingLocation()
            }
            override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
                when (manager.authorizationStatus) {
                    kCLAuthorizationStatusAuthorizedAlways,
                    kCLAuthorizationStatusAuthorizedWhenInUse -> {
                        manager.desiredAccuracy = 1000.0
                        status = "Finding precise location…"
                        manager.requestLocation()
                    }
                    kCLAuthorizationStatusNotDetermined -> status = "Allow location access"
                    else -> status = "Enable location access in iOS Settings"
                }
            }
        }
    }
    OutlinedButton(onClick = {
        manager.delegate = delegate
        manager.desiredAccuracy = 1000.0
        when (manager.authorizationStatus) {
            kCLAuthorizationStatusAuthorizedAlways,
            kCLAuthorizationStatusAuthorizedWhenInUse -> {
                status = "Finding precise location…"
                manager.requestLocation()
            }
            kCLAuthorizationStatusNotDetermined -> manager.requestWhenInUseAuthorization()
            else -> status = "Enable location access in iOS Settings"
        }
    }) { Text(status) }
}
