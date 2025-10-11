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

class AdminApiTest {

    @Test
    fun testAdminLoginSuccess() = testApplication {
        val loginData = """
            {
                "email": "admin@tourguidepro.com",
                "password": "admin123"
            }
        """.trimIndent()

        val response = client.post("/auth/admin/login") {
            contentType(ContentType.Application.Json)
            setBody(loginData)
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertTrue(responseBody.containsKey("token"))
        assertTrue(responseBody.containsKey("user"))
        assertEquals("ADMIN", responseBody["user"]?.jsonObject?.get("role")?.jsonPrimitive?.content)
    }

    @Test
    fun testAdminLoginInvalidCredentials() = testApplication {
        val loginData = """
            {
                "email": "admin@tourguidepro.com",
                "password": "wrongpassword"
            }
        """.trimIndent()

        val response = client.post("/auth/admin/login") {
            contentType(ContentType.Application.Json)
            setBody(loginData)
        }

        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun testGetUsersAsAdmin() = testApplication {
        val response = client.get("/admin/users") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertTrue(responseBody.containsKey("users"))
        assertTrue(responseBody.containsKey("pagination"))
    }

    @Test
    fun testGetUsersWithoutAdminAuth() = testApplication {
        val response = client.get("/admin/users")

        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun testGetUsersAsRegularUser() = testApplication {
        val response = client.get("/admin/users") {
            header(HttpHeaders.Authorization, "Bearer user-token")
        }

        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    @Test
    fun testGetToursForModeration() = testApplication {
        val response = client.get("/admin/tours") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertTrue(responseBody.containsKey("tours"))
        assertTrue(responseBody.containsKey("pagination"))
    }

    @Test
    fun testModerateTourApprove() = testApplication {
        val moderationData = """
            {
                "action": "approve"
            }
        """.trimIndent()

        val response = client.put("/admin/tours/test-tour-id/moderate") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
            contentType(ContentType.Application.Json)
            setBody(moderationData)
        }

        // Should succeed even if tour doesn't exist (for now)
        assertTrue(response.status == HttpStatusCode.OK || response.status == HttpStatusCode.NotFound)
    }

    @Test
    fun testModerateTourReject() = testApplication {
        val moderationData = """
            {
                "action": "reject",
                "reason": "Content violates platform guidelines"
            }
        """.trimIndent()

        val response = client.put("/admin/tours/test-tour-id/moderate") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
            contentType(ContentType.Application.Json)
            setBody(moderationData)
        }

        // Should succeed even if tour doesn't exist (for now)
        assertTrue(response.status == HttpStatusCode.OK || response.status == HttpStatusCode.NotFound)
    }

    @Test
    fun testGetBookingsForAdmin() = testApplication {
        val response = client.get("/admin/bookings") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertTrue(responseBody.containsKey("bookings"))
        assertTrue(responseBody.containsKey("pagination"))
    }

    @Test
    fun testGetPlatformStats() = testApplication {
        val response = client.get("/admin/stats") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertTrue(responseBody.containsKey("totalUsers"))
        assertTrue(responseBody.containsKey("totalTours"))
        assertTrue(responseBody.containsKey("totalBookings"))
        assertTrue(responseBody.containsKey("totalRevenue"))
    }

    @Test
    fun testAdminPagination() = testApplication {
        val response = client.get("/admin/users?page=1&limit=10") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        val pagination = responseBody["pagination"]?.jsonObject
        assertEquals(1, pagination?.get("page")?.jsonPrimitive?.int)
        assertEquals(10, pagination?.get("limit")?.jsonPrimitive?.int)
    }

    @Test
    fun testTourStatusFiltering() = testApplication {
        val response = client.get("/admin/tours?status=pending") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertTrue(responseBody.containsKey("tours"))
    }

    @Test
    fun testBookingStatusFiltering() = testApplication {
        val response = client.get("/admin/bookings?status=COMPLETED") {
            header(HttpHeaders.Authorization, "Bearer admin-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertTrue(responseBody.containsKey("bookings"))
    }
}
