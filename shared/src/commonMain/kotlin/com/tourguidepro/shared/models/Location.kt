package com.tourguidepro.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class Location(
    val id: String,
    val bookingId: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: String,
    val accuracy: Double,
    val speed: Double? = null,
    val altitude: Double? = null
)
