package com.tourguidepro.shared.api

import com.tourguidepro.shared.models.Tour
import com.tourguidepro.shared.models.Booking
import com.tourguidepro.shared.auth.AuthResponse
import com.tourguidepro.shared.auth.LoginRequest
import com.tourguidepro.shared.auth.RegisterRequest
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

expect class HttpClientFactory() {
    fun create(): HttpClient
}

class ApiClient(private val baseUrl: String) {
    private val client = HttpClientFactory().create()

    suspend fun login(request: LoginRequest): AuthResponse {
        return client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun register(request: RegisterRequest): AuthResponse {
        return client.post("$baseUrl/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getTours(search: String? = null, location: String? = null): List<Tour> {
        return client.get("$baseUrl/tours") {
            parameter("search", search)
            parameter("location", location)
        }.body()
    }

    suspend fun getTour(id: String): Tour {
        return client.get("$baseUrl/tours/$id").body()
    }

    suspend fun createBooking(tourId: String, date: String, notes: String? = null, token: String): Booking {
        return client.post("$baseUrl/bookings") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $token")
            setBody(mapOf(
                "tourId" to tourId,
                "date" to date,
                "notes" to notes
            ))
        }.body()
    }

    suspend fun getUserBookings(token: String): List<Booking> {
        return client.get("$baseUrl/bookings") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }.body()
    }
}
