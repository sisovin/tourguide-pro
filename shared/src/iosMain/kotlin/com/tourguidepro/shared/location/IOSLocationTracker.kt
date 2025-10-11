package com.tourguidepro.shared.location

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.CoreLocation.*
import kotlin.coroutines.resume

/**
 * iOS implementation of LocationTracker
 */
class IOSLocationTracker : LocationTracker {

    private val locationManager = CLLocationManager()
    private var locationDelegate: LocationDelegate? = null

    override suspend fun getCurrentLocation(): com.tourguidepro.shared.location.Location? {
        if (!hasLocationPermission()) return null

        return suspendCancellableCoroutine { continuation ->
            locationDelegate = LocationDelegate { location ->
                val sharedLocation = location?.let {
                    com.tourguidepro.shared.location.Location(
                        latitude = it.coordinate.latitude,
                        longitude = it.coordinate.longitude,
                        accuracy = it.horizontalAccuracy.toFloat(),
                        timestamp = (it.timestamp.timeIntervalSince1970 * 1000).toLong()
                    )
                }
                continuation.resume(sharedLocation)
            }

            locationManager.delegate = locationDelegate
            locationManager.desiredAccuracy = kCLLocationAccuracyBest
            locationManager.requestLocation()
        }
    }

    override fun startTracking(): Flow<com.tourguidepro.shared.location.Location> = callbackFlow {
        if (!hasLocationPermission()) {
            close()
            return@callbackFlow
        }

        locationDelegate = LocationDelegate { location ->
            location?.let {
                val sharedLocation = com.tourguidepro.shared.location.Location(
                    latitude = it.coordinate.latitude,
                    longitude = it.coordinate.longitude,
                    accuracy = it.horizontalAccuracy.toFloat(),
                    timestamp = (it.timestamp.timeIntervalSince1970 * 1000).toLong()
                )
                trySend(sharedLocation)
            }
        }

        locationManager.delegate = locationDelegate
        locationManager.desiredAccuracy = kCLLocationAccuracyBest
        locationManager.distanceFilter = 10.0 // Update every 10 meters
        locationManager.startUpdatingLocation()

        awaitClose {
            stopTracking()
        }
    }

    override fun stopTracking() {
        locationManager.stopUpdatingLocation()
        locationManager.delegate = null
        locationDelegate = null
    }

    override fun hasLocationPermission(): Boolean {
        val status = CLLocationManager.authorizationStatus()
        return status == kCLAuthorizationStatusAuthorizedWhenInUse ||
               status == kCLAuthorizationStatusAuthorizedAlways
    }

    override suspend fun requestLocationPermission(): Boolean {
        if (hasLocationPermission()) return true

        return suspendCancellableCoroutine { continuation ->
            locationManager.requestWhenInUseAuthorization()

            // In a real implementation, you'd need to observe the authorization status changes
            // For now, we'll just check after a delay
            continuation.resume(false)
        }
    }
}

/**
 * iOS location delegate
 */
private class LocationDelegate(
    private val onLocationUpdate: (CLLocation?) -> Unit
) : NSObject(), CLLocationManagerDelegateProtocol {

    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
        val location = didUpdateLocations.firstOrNull() as? CLLocation
        onLocationUpdate(location)
    }

    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
        onLocationUpdate(null)
    }
}
