package com.tourguidepro.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class Booking(
    val id: String,
    val userId: String,
    val tourId: String,
    val date: String,
    val status: String,
    val paymentId: String? = null,
    val notes: String? = null,
    val createdAt: String,
    val updatedAt: String
)
