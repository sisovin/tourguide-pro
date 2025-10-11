package com.tourguidepro.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val email: String,
    val name: String,
    val passwordHash: String,
    val role: String,
    val createdAt: String,
    val updatedAt: String
)
