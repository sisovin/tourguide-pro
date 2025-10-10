package com.tourguidepro.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class Tour(
    val id: String,
    val title: String,
    val description: String,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val price: Double,
    val duration: Int,
    val guideId: String,
    val multimedia: List<String>,
    val isActive: Boolean,
    val createdAt: String,
    val updatedAt: String
)
