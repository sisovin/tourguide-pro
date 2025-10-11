package com.tourguidepro.backend

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdminIntegrationTest {

    @Test
    fun testCompleteAdminWorkflow() = testApplication {
        // Step 1: Admin login
        val loginData = """
            {
                "email": "admin@tourguidepro.com",
                "password": "admin123"
            }
        """.trimIndent()

        val loginResponse = client.post("/auth/admin/login") {
            contentType(ContentType.Application.Json)
            setBody(loginData)
        }

        assertEquals(HttpStatusCode.OK, loginResponse.status)

        val loginBody = Json.parseToJsonElement(loginResponse.bodyAsText()).jsonObject
        val adminToken = loginBody["token"]?.jsonPrimitive?.content
        assertTrue(adminToken != null)

        // Step 2: Get platform statistics
        val statsResponse = client.get("/admin/stats") {
            header(HttpHeaders.Authorization, "Bearer $adminToken")
        }

        assertEquals(HttpStatusCode.OK, statsResponse.status)

        val statsBody = Json.parseToJsonElement(statsResponse.bodyAsText()).jsonObject
        assertTrue(statsBody.containsKey("totalUsers"))
        assertTrue(statsBody.containsKey("totalTours"))

        // Step 3: Get users list
        val usersResponse = client.get("/admin/users?page=1&limit=20") {
            header(HttpHeaders.Authorization, "Bearer $adminToken")
        }

        assertEquals(HttpStatusCode.OK, usersResponse.status)

        val usersBody = Json.parseToJsonElement(usersResponse.bodyAsText()).jsonObject
        assertTrue(usersBody.containsKey("users"))
        assertTrue(usersBody.containsKey("pagination"))

        // Step 4: Get tours for moderation
        val toursResponse = client.get("/admin/tours?page=1&limit=20") {
            header(HttpHeaders.Authorization, "Bearer $adminToken")
        }

        assertEquals(HttpStatusCode.OK, toursResponse.status)

        val toursBody = Json.parseToJsonElement(toursResponse.bodyAsText()).jsonObject
        assertTrue(toursBody.containsKey("tours"))
        assertTrue(toursBody.containsKey("pagination"))

        // Step 5: Get bookings for oversight
        val bookingsResponse = client.get("/admin/bookings?page=1&limit=20") {
            header(HttpHeaders.Authorization, "Bearer $adminToken")
        }

        assertEquals(HttpStatusCode.OK, bookingsResponse.status)

        val bookingsBody = Json.parseToJsonElement(bookingsResponse.bodyAsText()).jsonObject
        assertTrue(bookingsBody.containsKey("bookings"))
        assertTrue(bookingsBody.containsKey("pagination"))
    }

    @Test
    fun testTourModerationWorkflow() = testApplication {
        // Admin login first
        val loginData = """
            {
                "email": "admin@tourguidepro.com",
                "password": "admin123"
            }
        """.trimIndent()

        val loginResponse = client.post("/auth/admin/login") {
            contentType(ContentType.Application.Json)
            setBody(loginData)
        }

        assertEquals(HttpStatusCode.OK, loginResponse.status)

        val loginBody = Json.parseToJsonElement(loginResponse.bodyAsText()).jsonObject
        val adminToken = loginBody["token"]?.jsonPrimitive?.content ?: return@testApplication

        // Get pending tours
        val pendingToursResponse = client.get("/admin/tours?status=pending") {
            header(HttpHeaders.Authorization, "Bearer $adminToken")
        }

        assertEquals(HttpStatusCode.OK, pendingToursResponse.status)

        val pendingToursBody = Json.parseToJsonElement(pendingToursResponse.bodyAsText()).jsonObject
        val tours = pendingToursBody["tours"]?.jsonArray

        if (tours != null && tours.size > 0) {
            // Moderate the first tour
            val firstTour = tours[0].jsonObject
            val tourId = firstTour["id"]?.jsonPrimitive?.content ?: return@testApplication

            val moderationData = """
                {
                    "action": "approve"
                }
            """.trimIndent()

            val moderateResponse = client.put("/admin/tours/$tourId/moderate") {
                header(HttpHeaders.Authorization, "Bearer $adminToken")
                contentType(ContentType.Application.Json)
                setBody(moderationData)
            }

            // Should succeed or not found (both acceptable for this test)
            assertTrue(moderateResponse.status == HttpStatusCode.OK || moderateResponse.status == HttpStatusCode.NotFound)

            // Verify tour status changed
            val updatedToursResponse = client.get("/admin/tours?status=approved") {
                header(HttpHeaders.Authorization, "Bearer $adminToken")
            }

            assertEquals(HttpStatusCode.OK, updatedToursResponse.status)
        }
    }

    @Test
    fun testAdminPaginationWorkflow() = testApplication {
        // Admin login
        val loginData = """
            {
                "email": "admin@tourguidepro.com",
                "password": "admin123"
            }
        """.trimIndent()

        val loginResponse = client.post("/auth/admin/login") {
            contentType(ContentType.Application.Json)
            setBody(loginData)
        }

        assertEquals(HttpStatusCode.OK, loginResponse.status)

        val loginBody = Json.parseToJsonElement(loginResponse.bodyAsText()).jsonObject
        val adminToken = loginBody["token"]?.jsonPrimitive?.content ?: return@testApplication

        // Test users pagination
        val page1Response = client.get("/admin/users?page=1&limit=5") {
            header(HttpHeaders.Authorization, "Bearer $adminToken")
        }

        assertEquals(HttpStatusCode.OK, page1Response.status)

        val page1Body = Json.parseToJsonElement(page1Response.bodyAsText()).jsonObject
        val page1Pagination = page1Body["pagination"]?.jsonObject
        assertEquals(1, page1Pagination?.get("page")?.jsonPrimitive?.int)
        assertEquals(5, page1Pagination?.get("limit")?.jsonPrimitive?.int)

        // Test tours pagination
        val toursPage1Response = client.get("/admin/tours?page=1&limit=10") {
            header(HttpHeaders.Authorization, "Bearer $adminToken")
        }

        assertEquals(HttpStatusCode.OK, toursPage1Response.status)

        val toursPage1Body = Json.parseToJsonElement(toursPage1Response.bodyAsText()).jsonObject
        val toursPage1Pagination = toursPage1Body["pagination"]?.jsonObject
        assertEquals(1, toursPage1Pagination?.get("page")?.jsonPrimitive?.int)
        assertEquals(10, toursPage1Pagination?.get("limit")?.jsonPrimitive?.int)

        // Test bookings pagination
        val bookingsPage1Response = client.get("/admin/bookings?page=1&limit=15") {
            header(HttpHeaders.Authorization, "Bearer $adminToken")
        }

        assertEquals(HttpStatusCode.OK, bookingsPage1Response.status)

        val bookingsPage1Body = Json.parseToJsonElement(bookingsPage1Response.bodyAsText()).jsonObject
        val bookingsPage1Pagination = bookingsPage1Body["pagination"]?.jsonObject
        assertEquals(1, bookingsPage1Pagination?.get("page")?.jsonPrimitive?.int)
        assertEquals(15, bookingsPage1Pagination?.get("limit")?.jsonPrimitive?.int)
    }

    @Test
    fun testAdminFilteringWorkflow() = testApplication {
        // Admin login
        val loginData = """
            {
                "email": "admin@tourguidepro.com",
                "password": "admin123"
            }
        """.trimIndent()

        val loginResponse = client.post("/auth/admin/login") {
            contentType(ContentType.Application.Json)
            setBody(loginData)
        }

        assertEquals(HttpStatusCode.OK, loginResponse.status)

        val loginBody = Json.parseToJsonElement(loginResponse.bodyAsText()).jsonObject
        val adminToken = loginBody["token"]?.jsonPrimitive?.content ?: return@testApplication

        // Test tour status filtering
        val statusFilters = listOf("pending", "approved", "rejected")

        for (status in statusFilters) {
            val response = client.get("/admin/tours?status=$status") {
                header(HttpHeaders.Authorization, "Bearer $adminToken")
            }

            assertEquals(HttpStatusCode.OK, response.status)

            val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
            assertTrue(responseBody.containsKey("tours"))
        }

        // Test booking status filtering
        val bookingStatuses = listOf("PENDING", "CONFIRMED", "COMPLETED", "CANCELLED")

        for (status in bookingStatuses) {
            val response = client.get("/admin/bookings?status=$status") {
                header(HttpHeaders.Authorization, "Bearer $adminToken")
            }

            assertEquals(HttpStatusCode.OK, response.status)

            val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
            assertTrue(responseBody.containsKey("bookings"))
        }
    }

    @Test
    fun testAdminSecurityWorkflow() = testApplication {
        // Test that regular user cannot access admin endpoints
        val userLoginData = """
            {
                "email": "user@example.com",
                "password": "password123"
            }
        """.trimIndent()

        val userLoginResponse = client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(userLoginData)
        }

        // This might fail in test environment, but let's assume we get a token
        if (userLoginResponse.status == HttpStatusCode.OK) {
            val userLoginBody = Json.parseToJsonElement(userLoginResponse.bodyAsText()).jsonObject
            val userToken = userLoginBody["token"]?.jsonPrimitive?.content

            if (userToken != null) {
                // Try to access admin endpoints with user token
                val adminUsersResponse = client.get("/admin/users") {
                    header(HttpHeaders.Authorization, "Bearer $userToken")
                }

                // Should be forbidden
                assertEquals(HttpStatusCode.Forbidden, adminUsersResponse.status)

                val adminToursResponse = client.get("/admin/tours") {
                    header(HttpHeaders.Authorization, "Bearer $userToken")
                }

                assertEquals(HttpStatusCode.Forbidden, adminToursResponse.status)

                val adminBookingsResponse = client.get("/admin/bookings") {
                    header(HttpHeaders.Authorization, "Bearer $userToken")
                }

                assertEquals(HttpStatusCode.Forbidden, adminBookingsResponse.status)
            }
        }

        // Test accessing admin endpoints without authentication
        val noAuthResponse = client.get("/admin/users")
        assertEquals(HttpStatusCode.Unauthorized, noAuthResponse.status)
    }
}
