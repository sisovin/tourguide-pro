package com.tourguidepro.shared.error

/**
 * Base exception class for TourGuide Pro
 */
open class TourGuideException(
    message: String,
    cause: Throwable? = null,
    val errorCode: String? = null,
    val userMessage: String? = null
) : Exception(message, cause) {

    /**
     * Get user-friendly error message
     */
    open fun getUserFriendlyMessage(): String {
        return userMessage ?: when (errorCode) {
            "AUTH_INVALID_CREDENTIALS" -> "Invalid email or password. Please check your credentials and try again."
            "AUTH_TOKEN_EXPIRED" -> "Your session has expired. Please log in again."
            "AUTH_INSUFFICIENT_PERMISSIONS" -> "You don't have permission to perform this action."
            "BOOKING_TOUR_FULL" -> "This tour is fully booked. Please choose a different date or tour."
            "BOOKING_PAYMENT_FAILED" -> "Payment failed. Please check your payment information and try again."
            "BOOKING_ALREADY_EXISTS" -> "You already have a booking for this tour."
            "TOUR_NOT_FOUND" -> "The requested tour could not be found."
            "TOUR_NOT_AVAILABLE" -> "This tour is not currently available for booking."
            "USER_NOT_FOUND" -> "User account not found."
            "VALIDATION_INVALID_INPUT" -> "Please check your input and try again."
            "NETWORK_ERROR" -> "Network connection error. Please check your internet connection and try again."
            "SERVER_ERROR" -> "Something went wrong on our end. Please try again later."
            else -> "An unexpected error occurred. Please try again."
        }
    }

    /**
     * Get error category for UI handling
     */
    fun getErrorCategory(): ErrorCategory {
        return when (errorCode?.substringBefore("_")) {
            "AUTH" -> ErrorCategory.AUTHENTICATION
            "BOOKING" -> ErrorCategory.BOOKING
            "TOUR" -> ErrorCategory.TOUR
            "USER" -> ErrorCategory.USER
            "VALIDATION" -> ErrorCategory.VALIDATION
            "NETWORK" -> ErrorCategory.NETWORK
            "PAYMENT" -> ErrorCategory.PAYMENT
            else -> ErrorCategory.GENERAL
        }
    }
}

/**
 * Error categories for UI handling
 */
enum class ErrorCategory {
    AUTHENTICATION,
    BOOKING,
    TOUR,
    USER,
    VALIDATION,
    NETWORK,
    PAYMENT,
    GENERAL
}

/**
 * Authentication errors
 */
open class AuthenticationException(
    message: String = "Authentication failed",
    cause: Throwable? = null,
    errorCode: String? = null
) : TourGuideException(message, cause, errorCode ?: "AUTH_GENERAL")

class InvalidCredentialsException(
    message: String = "Invalid credentials"
) : AuthenticationException(message, errorCode = "AUTH_INVALID_CREDENTIALS")

class TokenExpiredException(
    message: String = "Token expired"
) : AuthenticationException(message, errorCode = "AUTH_TOKEN_EXPIRED")

class InsufficientPermissionsException(
    message: String = "Insufficient permissions"
) : AuthenticationException(message, errorCode = "AUTH_INSUFFICIENT_PERMISSIONS")

/**
 * Booking errors
 */
open class BookingException(
    message: String = "Booking error",
    cause: Throwable? = null,
    errorCode: String? = null
) : TourGuideException(message, cause, errorCode ?: "BOOKING_GENERAL")

class TourFullyBookedException(
    message: String = "Tour is fully booked"
) : BookingException(message, errorCode = "BOOKING_TOUR_FULL")

class PaymentFailedException(
    message: String = "Payment failed",
    cause: Throwable? = null
) : BookingException(message, cause, errorCode = "BOOKING_PAYMENT_FAILED")

class DuplicateBookingException(
    message: String = "Duplicate booking"
) : BookingException(message, errorCode = "BOOKING_ALREADY_EXISTS")

/**
 * Tour errors
 */
open class TourException(
    message: String = "Tour error",
    cause: Throwable? = null,
    errorCode: String? = null
) : TourGuideException(message, cause, errorCode ?: "TOUR_GENERAL")

class TourNotFoundException(
    message: String = "Tour not found"
) : TourException(message, errorCode = "TOUR_NOT_FOUND")

class TourNotAvailableException(
    message: String = "Tour not available"
) : TourException(message, errorCode = "TOUR_NOT_AVAILABLE")

/**
 * User errors
 */
open class UserException(
    message: String = "User error",
    cause: Throwable? = null,
    errorCode: String? = null
) : TourGuideException(message, cause, errorCode ?: "USER_GENERAL")

class UserNotFoundException(
    message: String = "User not found"
) : UserException(message, errorCode = "USER_NOT_FOUND")

/**
 * Validation errors
 */
class ValidationException(
    message: String = "Validation error",
    cause: Throwable? = null,
    val fieldErrors: Map<String, String> = emptyMap()
) : TourGuideException(message, cause, "VALIDATION_INVALID_INPUT") {

    override fun getUserFriendlyMessage(): String {
        return if (fieldErrors.isNotEmpty()) {
            "Please correct the following errors: ${fieldErrors.values.joinToString(", ")}"
        } else {
            super.getUserFriendlyMessage()
        }
    }
}

/**
 * Network errors
 */
class NetworkException(
    message: String = "Network error",
    cause: Throwable? = null
) : TourGuideException(message, cause, "NETWORK_ERROR")

/**
 * Server errors
 */
class ServerException(
    message: String = "Server error",
    cause: Throwable? = null
) : TourGuideException(message, cause, "SERVER_ERROR")

/**
 * Error response model for API
 */
data class ErrorResponse(
    val error: String,
    val message: String,
    val code: String? = null,
    val details: Map<String, Any>? = null
) {
    companion object {
        fun fromException(exception: TourGuideException): ErrorResponse {
            return ErrorResponse(
                error = exception.getErrorCategory().name.lowercase(),
                message = exception.getUserFriendlyMessage(),
                code = exception.errorCode,
                details = if (exception is ValidationException) {
                    mapOf("fieldErrors" to exception.fieldErrors)
                } else null
            )
        }
    }
}
