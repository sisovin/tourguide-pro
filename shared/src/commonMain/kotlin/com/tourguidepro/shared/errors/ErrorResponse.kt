package com.tourguidepro.shared.errors

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val error: String,
    val message: String,
    val statusCode: Int
)
