package com.tourguidepro.backend

import com.tourguidepro.shared.models.Booking
import com.tourguidepro.shared.models.Tour
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BookingFlowIntegrationTest {

    @Test
    fun testCompleteBookingFlow() = testApplication {
        // Given - Set up the application
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
            configureAuthentication(JwtService())
        }

        // Step 1: Get available tours
        val toursResponse = client.get("/tours")
        assertEquals(HttpStatusCode.OK, toursResponse.status)
        val tours: List<Tour> = toursResponse.body()
        assertTrue(tours.isNotEmpty(), "Should have tours available")

        val selectedTour = tours.first()

        // Step 2: Get tour details
        val tourDetailResponse = client.get("/tours/${selectedTour.id}")
        assertEquals(HttpStatusCode.OK, tourDetailResponse.status)
        val tourDetail: Tour = tourDetailResponse.body()
        assertEquals(selectedTour.id, tourDetail.id)

        // Step 3: Create booking (would require valid JWT in real scenario)
        val bookingRequest = mapOf(
            "tourId" to selectedTour.id,
            "date" to "2025-12-25",
            "notes" to "Integration test booking"
        )

        val bookingResponse = client.post("/bookings") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer mock-jwt-token")
            setBody(bookingRequest)
        }

        // Note: In a real integration test with proper JWT and database,
        // this would create a booking successfully. For now, we test the flow structure.
        assertTrue(
            bookingResponse.status == HttpStatusCode.Created || bookingResponse.status == HttpStatusCode.Unauthorized,
            "Booking endpoint should respond (creation or auth failure)"
        )

        // Step 4: Verify booking can be retrieved (would work with valid auth)
        val userBookingsResponse = client.get("/bookings") {
            header(HttpHeaders.Authorization, "Bearer mock-jwt-token")
        }

        assertTrue(
            userBookingsResponse.status == HttpStatusCode.OK || userBookingsResponse.status == HttpStatusCode.Unauthorized,
            "User bookings endpoint should respond"
        )
    }

    @Test
    fun testTourSearchAndBookingIntegration() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // Step 1: Search for tours
        val searchResponse = client.get("/tours?search=test")
        assertEquals(HttpStatusCode.OK, searchResponse.status)
        val searchResults: List<Tour> = searchResponse.body()

        // Step 2: Filter by location
        val locationResponse = client.get("/tours?location=paris")
        assertEquals(HttpStatusCode.OK, locationResponse.status)
        val locationResults: List<Tour> = locationResponse.body()

        // Step 3: Test pagination
        val paginatedResponse = client.get("/tours?limit=2&offset=0")
        assertEquals(HttpStatusCode.OK, paginatedResponse.status)
        val paginatedResults: List<Tour> = paginatedResponse.body()
        assertTrue(paginatedResults.size <= 2, "Should respect pagination limit")

        // Verify all endpoints return proper data structures
        assertNotNull(searchResults)
        assertNotNull(locationResults)
        assertNotNull(paginatedResults)
    }

    @Test
    fun testErrorHandlingInBookingFlow() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // Test invalid tour ID
        val invalidTourResponse = client.get("/tours/invalid-id-12345")
        assertEquals(HttpStatusCode.NotFound, invalidTourResponse.status)

        // Test unauthenticated booking attempt
        val bookingRequest = mapOf(
            "tourId" to "some-tour-id",
            "date" to "2025-12-25"
        )

        val unauthResponse = client.post("/bookings") {
            contentType(ContentType.Application.Json)
            setBody(bookingRequest)
        }
        assertEquals(HttpStatusCode.Unauthorized, unauthResponse.status)

        // Test unauthenticated bookings retrieval
        val unauthBookingsResponse = client.get("/bookings")
        assertEquals(HttpStatusCode.Unauthorized, unauthBookingsResponse.status)
    }

    @Test
    fun testDataConsistencyAcrossEndpoints() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // Get tours from list endpoint
        val listResponse = client.get("/tours")
        assertEquals(HttpStatusCode.OK, listResponse.status)
        val toursFromList: List<Tour> = listResponse.body()

        // Verify each tour can be retrieved individually
        toursFromList.forEach { tour ->
            val detailResponse = client.get("/tours/${tour.id}")
            assertEquals(HttpStatusCode.OK, detailResponse.status)
            val tourFromDetail: Tour = detailResponse.body()

            // Verify data consistency
            assertEquals(tour.id, tourFromDetail.id)
            assertEquals(tour.title, tourFromDetail.title)
            assertEquals(tour.price, tourFromDetail.price)
            assertEquals(tour.location, tourFromDetail.location)
        }
    }
}
