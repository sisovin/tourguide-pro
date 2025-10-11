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
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking

class TourManagementIntegrationTest {

    @Test
    fun testCompleteTourLifecycle() = testApplication {
        // Step 1: Create a tour
        val tourData = """
            {
                "title": "Integration Test Tour",
                "description": "A complete tour lifecycle test",
                "location": "Test City, TC",
                "latitude": 40.7128,
                "longitude": -74.0060,
                "price": 125.00,
                "duration": 3,
                "multimedia": ["https://example.com/tour-image.jpg"]
            }
        """.trimIndent()

        val createResponse = client.post("/tours") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            contentType(ContentType.Application.Json)
            setBody(tourData)
        }

        assertEquals(HttpStatusCode.Created, createResponse.status)

        val createBody = Json.parseToJsonElement(createResponse.bodyAsText()).jsonObject
        val tourId = createBody["id"]?.jsonPrimitive?.content
        assertTrue(tourId != null)

        // Step 2: Verify tour appears in guide's tour list
        val listResponse = client.get("/tours?guideId=test-guide-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
        }

        assertEquals(HttpStatusCode.OK, listResponse.status)

        val listBody = Json.parseToJsonElement(listResponse.bodyAsText()).jsonArray
        val createdTour = listBody.find { tour ->
            tour.jsonObject["id"]?.jsonPrimitive?.content == tourId
        }
        assertTrue(createdTour != null)

        // Step 3: Update the tour
        val updateData = """
            {
                "title": "Updated Integration Test Tour",
                "price": 150.00,
                "description": "Updated description for integration test"
            }
        """.trimIndent()

        val updateResponse = client.put("/tours/$tourId") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            contentType(ContentType.Application.Json)
            setBody(updateData)
        }

        assertEquals(HttpStatusCode.OK, updateResponse.status)

        val updateBody = Json.parseToJsonElement(updateResponse.bodyAsText()).jsonObject
        assertEquals("Updated Integration Test Tour", updateBody["title"]?.jsonPrimitive?.content)
        assertEquals(150.00, updateBody["price"]?.jsonPrimitive?.double)

        // Step 4: Verify tour appears in public tour list
        val publicListResponse = client.get("/tours") {
            // No auth required for public listing
        }

        assertEquals(HttpStatusCode.OK, publicListResponse.status)

        val publicListBody = Json.parseToJsonElement(publicListResponse.bodyAsText()).jsonArray
        val publicTour = publicListBody.find { tour ->
            tour.jsonObject["id"]?.jsonPrimitive?.content == tourId
        }
        assertTrue(publicTour != null)

        // Step 5: Deactivate the tour
        val deactivateResponse = client.put("/tours/$tourId") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            contentType(ContentType.Application.Json)
            setBody("""{"isActive": false}""")
        }

        assertEquals(HttpStatusCode.OK, deactivateResponse.status)

        // Step 6: Verify deactivated tour doesn't appear in public list
        val publicListAfterDeactivate = client.get("/tours") {}

        val publicListAfterBody = Json.parseToJsonElement(publicListAfterDeactivate.bodyAsText()).jsonArray
        val deactivatedTour = publicListAfterBody.find { tour ->
            tour.jsonObject["id"]?.jsonPrimitive?.content == tourId
        }
        assertTrue(deactivatedTour == null)

        // Step 7: But still appears in guide's list
        val guideListAfterDeactivate = client.get("/tours?guideId=test-guide-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
        }

        val guideListAfterBody = Json.parseToJsonElement(guideListAfterDeactivate.bodyAsText()).jsonArray
        val guideTourAfter = guideListAfterBody.find { tour ->
            tour.jsonObject["id"]?.jsonPrimitive?.content == tourId
        }
        assertTrue(guideTourAfter != null)
        assertEquals(false, guideTourAfter?.jsonObject?.get("isActive")?.jsonPrimitive?.boolean)

        // Step 8: Delete the tour
        val deleteResponse = client.delete("/tours/$tourId") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
        }

        assertEquals(HttpStatusCode.OK, deleteResponse.status)

        // Step 9: Verify tour is completely removed
        val finalGuideList = client.get("/tours?guideId=test-guide-id") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
        }

        val finalGuideListBody = Json.parseToJsonElement(finalGuideList.bodyAsText()).jsonArray
        val deletedTour = finalGuideListBody.find { tour ->
            tour.jsonObject["id"]?.jsonPrimitive?.content == tourId
        }
        assertTrue(deletedTour == null)
    }

    @Test
    fun testTourCreationWithMultimedia() = testApplication {
        // First upload multimedia
        val multipartData = """
            --boundary
            Content-Disposition: form-data; name="files"; filename="tour-image.jpg"
            Content-Type: image/jpeg

            fake-jpeg-data-for-tour
            --boundary--
        """.trimIndent()

        val uploadResponse = client.post("/upload/multimedia") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            header(HttpHeaders.ContentType, "multipart/form-data; boundary=boundary")
            setBody(multipartData)
        }

        assertEquals(HttpStatusCode.OK, uploadResponse.status)

        val uploadBody = Json.parseToJsonElement(uploadResponse.bodyAsText()).jsonObject
        val urls = uploadBody["urls"]?.jsonArray
        assertTrue(urls?.size == 1)

        val imageUrl = urls?.get(0)?.jsonPrimitive?.content

        // Create tour with multimedia
        val tourData = """
            {
                "title": "Tour with Multimedia",
                "description": "Testing multimedia integration",
                "location": "Media City",
                "latitude": 34.0522,
                "longitude": -118.2437,
                "price": 89.99,
                "duration": 2,
                "multimedia": ["$imageUrl"]
            }
        """.trimIndent()

        val createResponse = client.post("/tours") {
            header(HttpHeaders.Authorization, "Bearer test-guide-token")
            contentType(ContentType.Application.Json)
            setBody(tourData)
        }

        assertEquals(HttpStatusCode.Created, createResponse.status)

        val createBody = Json.parseToJsonElement(createResponse.bodyAsText()).jsonObject
        val multimedia = createBody["multimedia"]?.jsonArray
        assertTrue(multimedia?.size == 1)
        assertEquals(imageUrl, multimedia?.get(0)?.jsonPrimitive?.content)
    }

    @Test
    fun testConcurrentTourOperations() = testApplication {
        runBlocking {
            // Test creating multiple tours simultaneously
            val tourPromises = (1..3).map { index ->
                async {
                    val tourData = """
                        {
                            "title": "Concurrent Tour $index",
                            "description": "Testing concurrent operations",
                            "location": "Concurrent City $index",
                            "latitude": ${40.7128 + index * 0.01},
                            "longitude": ${-74.0060 + index * 0.01},
                            "price": ${100.0 + index * 10},
                            "duration": ${2 + index},
                            "multimedia": []
                        }
                    """.trimIndent()

                    val response = client.post("/tours") {
                        header(HttpHeaders.Authorization, "Bearer test-guide-token")
                        contentType(ContentType.Application.Json)
                        setBody(tourData)
                    }

                    response.status to response.bodyAsText()
                }
            }

            // Wait for all operations to complete
            val results = tourPromises.map { it.await() }

            // Verify all tours were created successfully
            results.forEach { (status, _) ->
                assertEquals(HttpStatusCode.Created, status)
            }

            // Verify all tours appear in the guide's list
            val listResponse = client.get("/tours?guideId=test-guide-id") {
                header(HttpHeaders.Authorization, "Bearer test-guide-token")
            }

            assertEquals(HttpStatusCode.OK, listResponse.status)

            val listBody = Json.parseToJsonElement(listResponse.bodyAsText()).jsonArray
            val concurrentTours = listBody.filter { tour ->
                tour.jsonObject["title"]?.jsonPrimitive?.content?.startsWith("Concurrent Tour") == true
            }

            assertEquals(3, concurrentTours.size)
        }
    }

    @Test
    fun testTourSearchAndFiltering() = testApplication {
        // Create test tours with different attributes
        val toursData = listOf(
            """
                {
                    "title": "Beach Paradise Tour",
                    "description": "Relaxing beach experience",
                    "location": "Miami Beach, FL",
                    "latitude": 25.7617,
                    "longitude": -80.1918,
                    "price": 75.00,
                    "duration": 2,
                    "multimedia": []
                }
            """,
            """
                {
                    "title": "Mountain Adventure",
                    "description": "Exciting mountain hiking",
                    "location": "Denver, CO",
                    "latitude": 39.7392,
                    "longitude": -104.9903,
                    "price": 150.00,
                    "duration": 4,
                    "multimedia": []
                }
            """,
            """
                {
                    "title": "City Explorer",
                    "description": "Urban exploration experience",
                    "location": "New York City, NY",
                    "latitude": 40.7128,
                    "longitude": -74.0060,
                    "price": 200.00,
                    "duration": 3,
                    "multimedia": []
                }
            """
        )

        // Create all tours
        toursData.forEach { tourData ->
            val response = client.post("/tours") {
                header(HttpHeaders.Authorization, "Bearer test-guide-token")
                contentType(ContentType.Application.Json)
                setBody(tourData)
            }
            assertEquals(HttpStatusCode.Created, response.status)
        }

        // Test search by title
        val searchResponse = client.get("/tours?search=Beach") {}
        assertEquals(HttpStatusCode.OK, searchResponse.status)

        val searchBody = Json.parseToJsonElement(searchResponse.bodyAsText()).jsonArray
        assertEquals(1, searchBody.size)
        assertEquals("Beach Paradise Tour", searchBody[0].jsonObject["title"]?.jsonPrimitive?.content)

        // Test search by location
        val locationResponse = client.get("/tours?location=Denver") {}
        assertEquals(HttpStatusCode.OK, locationResponse.status)

        val locationBody = Json.parseToJsonElement(locationResponse.bodyAsText()).jsonArray
        assertEquals(1, locationBody.size)
        assertEquals("Mountain Adventure", locationBody[0].jsonObject["title"]?.jsonPrimitive?.content)

        // Test pagination
        val paginatedResponse = client.get("/tours?limit=2&offset=0") {}
        assertEquals(HttpStatusCode.OK, paginatedResponse.status)

        val paginatedBody = Json.parseToJsonElement(paginatedResponse.bodyAsText()).jsonArray
        assertTrue(paginatedBody.size <= 2)
    }
}
