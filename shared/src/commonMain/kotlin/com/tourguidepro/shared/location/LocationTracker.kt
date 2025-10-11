package com.tourguidepro.shared.location

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock

/**
 * Location data class
 */
data class Location(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = null,
    val timestamp: Long = Clock.System.now().toEpochMilliseconds()
)

/**
 * Location tracking interface
 */
interface LocationTracker {
    /**
     * Get current location
     */
    suspend fun getCurrentLocation(): Location?

    /**
     * Start location tracking
     */
    fun startTracking(): Flow<Location>

    /**
     * Stop location tracking
     */
    fun stopTracking()

    /**
     * Check if location permissions are granted
     */
    fun hasLocationPermission(): Boolean

    /**
     * Request location permissions
     */
    suspend fun requestLocationPermission(): Boolean
}

/**
 * Location tracking permissions
 */
enum class LocationPermission {
    GRANTED,
    DENIED,
    NOT_DETERMINED
}

/**
 * Location tracking accuracy
 */
enum class LocationAccuracy {
    LOW,
    MEDIUM,
    HIGH
}
