package com.tourguidepro.backend

import com.tourguidepro.shared.models.Tour
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TourApiTest {

    @Test
    fun testGetToursReturnsList() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // When
        val response = client.get("/tours")

        // Then
        assertEquals(HttpStatusCode.OK, response.status)
        val tours: List<Tour> = response.body()
        assertTrue(tours.isNotEmpty(), "Should return at least one tour")
    }

    @Test
    fun testGetToursWithSearchFilter() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // When
        val response = client.get("/tours?search=test")

        // Then
        assertEquals(HttpStatusCode.OK, response.status)
        val tours: List<Tour> = response.body()
        // Note: In a real test, we'd check that results match the search criteria
        // For now, just verify the endpoint responds correctly
    }

    @Test
    fun testGetToursWithLocationFilter() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // When
        val response = client.get("/tours?location=paris")

        // Then
        assertEquals(HttpStatusCode.OK, response.status)
        val tours: List<Tour> = response.body()
        // Note: In a real test, we'd check that results match the location criteria
    }

    @Test
    fun testGetTourByIdReturnsTour() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // First get a tour ID from the list
        val listResponse = client.get("/tours")
        val tours: List<Tour> = listResponse.body()
        assertTrue(tours.isNotEmpty(), "Need at least one tour for this test")

        val tourId = tours.first().id

        // When
        val response = client.get("/tours/$tourId")

        // Then
        assertEquals(HttpStatusCode.OK, response.status)
        val tour: Tour = response.body()
        assertEquals(tourId, tour.id)
    }

    @Test
    fun testGetTourByInvalidIdReturnsNotFound() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // When
        val response = client.get("/tours/invalid-id")

        // Then
        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun testGetToursWithPagination() = testApplication {
        // Given
        application {
            configureRouting(ServiceConfig(), DatabaseConfig())
        }

        // When
        val response = client.get("/tours?limit=5&offset=0")

        // Then
        assertEquals(HttpStatusCode.OK, response.status)
        val tours: List<Tour> = response.body()
        assertTrue(tours.size <= 5, "Should return at most 5 tours")
    }
}
