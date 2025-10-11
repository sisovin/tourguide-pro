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

class GuideApiTest {

    @Test
    fun testCreateTourSuccess() = testApplication {
        // Setup test data
        val tourData = """
            {
                "title": "Test Tour",
                "description": "A test tour for guide",
                "location": "Test City",
                "latitude": 40.7128,
                "longitude": -74.0060,
                "price": 99.99,
                "duration": 4,
                "multimedia": ["https://example.com/image1.jpg"]
            }
        """.trimIndent()

        // Test creating a tour
        val response = client.post("/tours") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            contentType(ContentType.Application.Json)
            setBody(tourData)
        }

        assertEquals(HttpStatusCode.Created, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertTrue(responseBody.containsKey("id"))
        assertEquals("Test Tour", responseBody["title"]?.jsonPrimitive?.content)
        assertEquals("test-guide-id", responseBody["guideId"]?.jsonPrimitive?.content)
    }

    @Test
    fun testCreateTourUnauthorized() = testApplication {
        val tourData = """
            {
                "title": "Test Tour",
                "description": "A test tour",
                "location": "Test City",
                "latitude": 40.7128,
                "longitude": -74.0060,
                "price": 99.99,
                "duration": 4,
                "multimedia": []
            }
        """.trimIndent()

        val response = client.post("/tours") {
            contentType(ContentType.Application.Json)
            setBody(tourData)
        }

        assertEquals(HttpStatusCode.Unauthorized, response.status)
    }

    @Test
    fun testCreateTourInvalidData() = testApplication {
        val invalidTourData = """
            {
                "title": "",
                "description": "A test tour",
                "location": "Test City",
                "price": -10,
                "duration": 4
            }
        """.trimIndent()

        val response = client.post("/tours") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            contentType(ContentType.Application.Json)
            setBody(invalidTourData)
        }

        // Should return bad request for invalid data
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun testUpdateTourSuccess() = testApplication {
        val updateData = """
            {
                "title": "Updated Tour Title",
                "price": 149.99,
                "description": "Updated description"
            }
        """.trimIndent()

        val response = client.put("/tours/test-tour-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            contentType(ContentType.Application.Json)
            setBody(updateData)
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertEquals("Updated Tour Title", responseBody["title"]?.jsonPrimitive?.content)
        assertEquals(149.99, responseBody["price"]?.jsonPrimitive?.double)
    }

    @Test
    fun testUpdateTourNotOwner() = testApplication {
        val updateData = """
            {
                "title": "Updated Tour Title"
            }
        """.trimIndent()

        val response = client.put("/tours/other-guide-tour-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            contentType(ContentType.Application.Json)
            setBody(updateData)
        }

        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    @Test
    fun testDeleteTourSuccess() = testApplication {
        val response = client.delete("/tours/test-tour-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        assertEquals("Tour deleted successfully", responseBody["message"]?.jsonPrimitive?.content)
    }

    @Test
    fun testDeleteTourNotFound() = testApplication {
        val response = client.delete("/tours/non-existent-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
        }

        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun testGetGuideTours() = testApplication {
        val response = client.get("/tours?guideId=test-guide-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonArray
        assertTrue(responseBody.size >= 0) // Could be empty or have tours

        // If there are tours, verify they belong to the guide
        responseBody.forEach { tour ->
            val tourObj = tour.jsonObject
            assertEquals("test-guide-id", tourObj["guideId"]?.jsonPrimitive?.content)
        }
    }

    @Test
    fun testGetGuideToursUnauthorized() = testApplication {
        val response = client.get("/tours?guideId=other-guide-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
        }

        // Should not be able to access other guide's tours
        assertEquals(HttpStatusCode.Forbidden, response.status)
    }

    @Test
    fun testMultimediaUpload() = testApplication {
        val multipartData = """
            --boundary
            Content-Disposition: form-data; name="files"; filename="test-image.jpg"
            Content-Type: image/jpeg

            fake-image-data
            --boundary--
        """.trimIndent()

        val response = client.post("/upload/multimedia") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            header(HttpHeaders.ContentType, "multipart/form-data; boundary=boundary")
            setBody(multipartData)
        }

        assertEquals(HttpStatusCode.OK, response.status)

        val responseBody = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        val urls = responseBody["urls"]?.jsonArray
        assertTrue(urls?.size == 1)
    }

    @Test
    fun testMultimediaUploadInvalidFile() = testApplication {
        val multipartData = """
            --boundary
            Content-Disposition: form-data; name="files"; filename="test.exe"
            Content-Type: application/octet-stream

            fake-executable-data
            --boundary--
        """.trimIndent()

        val response = client.post("/upload/multimedia") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            header(HttpHeaders.ContentType, "multipart/form-data; boundary=boundary")
            setBody(multipartData)
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }
}
