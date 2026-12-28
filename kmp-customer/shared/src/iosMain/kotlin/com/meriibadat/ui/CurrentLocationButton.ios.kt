package com.meriibadat.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
    val manager = remember { CLLocationManager() }
    val delegate = remember {
        object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                val location = didUpdateLocations.lastOrNull() as? CLLocation ?: return
                val fresh = kotlin.math.abs(location.timestamp.timeIntervalSinceNow) <= 15.0
                val accurate = location.horizontalAccuracy >= 0.0 && location.horizontalAccuracy <= 1000.0
                if (fresh && accurate) {
                    onLocation(location.coordinate.latitude, location.coordinate.longitude)
                    manager.stopUpdatingLocation()
                } else {
                    manager.startUpdatingLocation()
                }
            }
            override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
                manager.stopUpdatingLocation()
            }
            override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
                when (manager.authorizationStatus) {
                    kCLAuthorizationStatusAuthorizedAlways,
                    kCLAuthorizationStatusAuthorizedWhenInUse -> manager.requestLocation()
                    kCLAuthorizationStatusNotDetermined -> manager.requestWhenInUseAuthorization()
                    else -> Unit
                }
            }
        }
    }
    LaunchedEffect(refreshKey) {
        if (refreshKey > 0) {
            manager.delegate = delegate
            manager.desiredAccuracy = 100.0
            manager.distanceFilter = 0.0
            when (manager.authorizationStatus) {
                kCLAuthorizationStatusAuthorizedAlways,
                kCLAuthorizationStatusAuthorizedWhenInUse -> manager.requestLocation()
                kCLAuthorizationStatusNotDetermined -> manager.requestWhenInUseAuthorization()
                else -> Unit
            }
        }
    }
}
