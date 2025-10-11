package com.tourguidepro.backend

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import com.tourguidepro.backend.auth.JwtService
import io.github.cdimascio.dotenv.dotenv
import com.tourguidepro.backend.api.DatabaseConfig
import com.tourguidepro.backend.api.ServiceConfig
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import com.tourguidepro.shared.models.Tour
import com.tourguidepro.shared.models.Booking
import com.tourguidepro.shared.models.User
import io.ktor.server.routing.*
import io.ktor.server.auth.authenticate
import org.litote.kmongo.eq
import org.litote.kmongo.and
import com.mongodb.client.model.Filters
import org.bson.conversions.Bson
import at.favre.lib.crypto.bcrypt.BCrypt

fun main() {
    val dotenv = dotenv()
    val databaseConfig = DatabaseConfig()
    val serviceConfig = ServiceConfig(databaseConfig, dotenv)

    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
            })
        }
        install(CORS) {
            anyHost()
            allowMethod(io.ktor.http.HttpMethod.Options)
            allowMethod(io.ktor.http.HttpMethod.Get)
            allowMethod(io.ktor.http.HttpMethod.Post)
            allowMethod(io.ktor.http.HttpMethod.Put)
            allowMethod(io.ktor.http.HttpMethod.Delete)
            allowHeader(io.ktor.http.HttpHeaders.Authorization)
            allowHeader(io.ktor.http.HttpHeaders.ContentType)
        }
        install(Authentication) {
            jwt("auth-jwt") {
                verifier(serviceConfig.jwtService.getVerifier())
                validate { credential ->
                    if (credential.payload.subject != null) {
                        JWTPrincipal(credential.payload)
                    } else {
                        null
                    }
                }
            }
        }

        configureRouting(serviceConfig, databaseConfig)
        configureDatabase()
        configureAuthentication(serviceConfig, databaseConfig)
    }.start(wait = true)
}

fun Application.configureRouting(serviceConfig: ServiceConfig, databaseConfig: DatabaseConfig) {
    routing {
        // Health check
        get("/") {
            call.respondText("TourGuide Pro API is running!")
        }

        // Tour routes
        route("/tours") {
            get {
                // Get all tours with optional search/filter
                val search = call.request.queryParameters["search"]
                val location = call.request.queryParameters["location"]
                val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
                val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

                val tours = getTours(databaseConfig, search, location, limit, offset)
                call.respond(tours)
            }

            get("/{id}") {
                val id = call.parameters["id"] ?: return@get call.respond(HttpStatusCode.BadRequest, "Tour ID required")
                val tour = getTourById(databaseConfig, id)
                if (tour != null) {
                    call.respond(tour)
                } else {
                    call.respond(HttpStatusCode.NotFound, "Tour not found")
                }
            }

            // Guide-specific routes (require authentication)
            authenticate("auth-jwt") {
                post {
                    val principal = call.principal<JWTPrincipal>() ?: return@post call.respond(HttpStatusCode.Unauthorized)
                    val guideId = principal.payload.subject

                    // Verify user is a guide
                    if (!isUserGuide(databaseConfig, guideId)) {
                        return@post call.respond(HttpStatusCode.Forbidden, "Only tour guides can create tours")
                    }

                    val tourRequest = call.receive<TourCreateRequest>()
                    val tour = createTour(databaseConfig, guideId, tourRequest)
                    call.respond(HttpStatusCode.Created, tour)
                }

                put("/{id}") {
                    val principal = call.principal<JWTPrincipal>() ?: return@put call.respond(HttpStatusCode.Unauthorized)
                    val guideId = principal.payload.subject
                    val tourId = call.parameters["id"] ?: return@put call.respond(HttpStatusCode.BadRequest, "Tour ID required")

                    // Verify guide owns the tour
                    if (!isTourOwner(databaseConfig, tourId, guideId)) {
                        return@put call.respond(HttpStatusCode.Forbidden, "You can only update your own tours")
                    }

                    val tourRequest = call.receive<TourUpdateRequest>()
                    val updatedTour = updateTour(databaseConfig, tourId, tourRequest)
                    if (updatedTour != null) {
                        call.respond(updatedTour)
                    } else {
                        call.respond(HttpStatusCode.NotFound, "Tour not found")
                    }
                }

                delete("/{id}") {
                    val principal = call.principal<JWTPrincipal>() ?: return@delete call.respond(HttpStatusCode.Unauthorized)
                    val guideId = principal.payload.subject
                    val tourId = call.parameters["id"] ?: return@delete call.respond(HttpStatusCode.BadRequest, "Tour ID required")

                    // Verify guide owns the tour
                    if (!isTourOwner(databaseConfig, tourId, guideId)) {
                        return@delete call.respond(HttpStatusCode.Forbidden, "You can only delete your own tours")
                    }

                    val deleted = deleteTour(databaseConfig, tourId)
                    if (deleted) {
                        call.respond(mapOf("message" to "Tour deleted successfully"))
                    } else {
                        call.respond(HttpStatusCode.NotFound, "Tour not found")
                    }
                }

                get("?guideId={guideId}") {
                    val principal = call.principal<JWTPrincipal>() ?: return@get call.respond(HttpStatusCode.Unauthorized)
                    val userId = principal.payload.subject
                    val guideId = call.request.queryParameters["guideId"]

                    // Allow guides to see their own tours, or admins to see any guide's tours
                    if (guideId != userId && !isUserAdmin(databaseConfig, userId)) {
                        return@get call.respond(HttpStatusCode.Forbidden, "Access denied")
                    }

                    val tours = getGuideTours(databaseConfig, guideId ?: userId)
                    call.respond(tours)
                }
            }
        }

        // Booking routes (require authentication)
        authenticate("auth-jwt") {
            route("/bookings") {
                post {
                    val principal = call.principal<JWTPrincipal>() ?: return@post call.respond(HttpStatusCode.Unauthorized)
                    val userId = principal.payload.subject

                    val bookingRequest = call.receive<BookingRequest>()
                    val booking = createBooking(databaseConfig, serviceConfig, userId, bookingRequest)
                    call.respond(HttpStatusCode.Created, booking)
                }

                get {
                    val principal = call.principal<JWTPrincipal>() ?: return@get call.respond(HttpStatusCode.Unauthorized)
                    val userId = principal.payload.subject

                    val bookings = getUserBookings(databaseConfig, userId)
                    call.respond(bookings)
                }
            }
        }

        // Multimedia upload routes (require authentication)
        authenticate("auth-jwt") {
            route("/upload") {
                post("/multimedia") {
                    val principal = call.principal<JWTPrincipal>() ?: return@post call.respond(HttpStatusCode.Unauthorized)
                    val userId = principal.payload.subject

                    // TODO: Implement multimedia upload
                    call.respond(HttpStatusCode.NotImplemented, "Multimedia upload not yet implemented")
                }
            }
        }

        // Admin routes (require admin authentication)
        authenticate("auth-jwt") {
            route("/admin") {
                // Verify admin role
                intercept(ApplicationCallPipeline.Call) {
                    val principal = call.principal<JWTPrincipal>() ?: return@intercept call.respond(HttpStatusCode.Unauthorized)
                    val userId = principal.payload.subject

                    if (!isUserAdmin(databaseConfig, userId)) {
                        return@intercept call.respond(HttpStatusCode.Forbidden, "Admin access required")
                    }
                }

                route("/users") {
                    get {
                        val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
                        val offset = (page - 1) * limit

                        val users = getUsersPaginated(databaseConfig, limit, offset)
                        val totalUsers = getTotalUserCount(databaseConfig)
                        val totalPages = (totalUsers + limit - 1) / limit

                        call.respond(mapOf(
                            "users" to users,
                            "pagination" to mapOf(
                                "page" to page,
                                "limit" to limit,
                                "total" to totalUsers,
                                "totalPages" to totalPages
                            )
                        ))
                    }
                }

                route("/tours") {
                    get {
                        val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
                        val offset = (page - 1) * limit
                        val status = call.request.queryParameters["status"] // "pending", "approved", "rejected"

                        val tours = getToursForModeration(databaseConfig, limit, offset, status)
                        val totalTours = getTotalTourCount(databaseConfig, status)
                        val totalPages = (totalTours + limit - 1) / limit

                        call.respond(mapOf(
                            "tours" to tours,
                            "pagination" to mapOf(
                                "page" to page,
                                "limit" to limit,
                                "total" to totalTours,
                                "totalPages" to totalPages
                            )
                        ))
                    }

                    put("/{id}/moderate") {
                        val tourId = call.parameters["id"] ?: return@put call.respond(HttpStatusCode.BadRequest, "Tour ID required")
                        val moderationRequest = call.receive<ModerationRequest>()

                        val success = moderateTour(databaseConfig, tourId, moderationRequest)
                        if (success) {
                            call.respond(mapOf("message" to "Tour moderated successfully"))
                        } else {
                            call.respond(HttpStatusCode.NotFound, "Tour not found")
                        }
                    }
                }

                route("/bookings") {
                    get {
                        val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
                        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
                        val offset = (page - 1) * limit
                        val status = call.request.queryParameters["status"]

                        val bookings = getBookingsForAdmin(databaseConfig, limit, offset, status)
                        val totalBookings = getTotalBookingCount(databaseConfig, status)
                        val totalPages = (totalBookings + limit - 1) / limit

                        call.respond(mapOf(
                            "bookings" to bookings,
                            "pagination" to mapOf(
                                "page" to page,
                                "limit" to limit,
                                "total" to totalBookings,
                                "totalPages" to totalPages
                            )
                        ))
                    }
                }

                get("/stats") {
                    val stats = getPlatformStats(databaseConfig)
                    call.respond(stats)
                }
            }
        }
    }
}

fun Application.configureDatabase() {
    // TODO: Implement database configuration
}

fun Application.configureAuthentication(serviceConfig: ServiceConfig, databaseConfig: DatabaseConfig) {
    routing {
        route("/auth") {
            post("/register") {
                try {
                    val registerRequest = call.receive<RegisterRequest>()

                    // Check if user already exists
                    val existingUser = databaseConfig.users.findOne("{email: '${registerRequest.email}'}")
                    if (existingUser != null) {
                        call.respond(HttpStatusCode.Conflict, mapOf("error" to "User with this email already exists"))
                        return@post
                    }

                    // Check if this is the first user (make them SUPER_ADMIN)
                    val userCount = databaseConfig.users.countDocuments().toInt()
                    val role = if (userCount == 0) "SUPER_ADMIN" else "TOURIST"

                    // Hash the password
                    val passwordHash = BCrypt.withDefaults().hashToString(12, registerRequest.password.toCharArray())

                    // Create user
                    val userId = "user_${System.currentTimeMillis()}"
                    val currentTime = java.time.Instant.now().toString()
                    val user = User(
                        id = userId,
                        email = registerRequest.email,
                        name = registerRequest.name,
                        passwordHash = passwordHash,
                        role = role,
                        createdAt = currentTime,
                        updatedAt = currentTime
                    )

                    databaseConfig.users.insertOne(user)

                    // Generate tokens
                    val token = serviceConfig.jwtService.generateToken(userId, registerRequest.email, role)
                    val refreshToken = serviceConfig.jwtService.generateRefreshToken(userId)

                    // Send welcome email
                    try {
                        serviceConfig.sendGridService.sendWelcomeEmail(registerRequest.email, registerRequest.name, role)
                    } catch (e: Exception) {
                        // Log email error but don't fail registration
                        println("Failed to send welcome email: ${e.message}")
                    }

                    val userResponse = UserResponse(
                        id = userId,
                        email = registerRequest.email,
                        name = registerRequest.name,
                        role = role
                    )

                    val authResponse = AuthResponse(
                        token = token,
                        refreshToken = refreshToken,
                        user = userResponse
                    )

                    call.respond(authResponse)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
                }
            }

            post("/login") {
                try {
                    val loginRequest = call.receive<LoginRequest>()

                    // Find user by email
                    val user = databaseConfig.users.findOne("{email: '${loginRequest.email}'}")
                    if (user == null) {
                        call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
                        return@post
                    }

                    // Verify password
                    val passwordVerified = BCrypt.verifyer().verify(loginRequest.password.toCharArray(), user.passwordHash).verified
                    if (!passwordVerified) {
                        call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid credentials"))
                        return@post
                    }

                    // Generate tokens
                    val token = serviceConfig.jwtService.generateToken(user.id, user.email, user.role)
                    val refreshToken = serviceConfig.jwtService.generateRefreshToken(user.id)

                    val userResponse = UserResponse(
                        id = user.id,
                        email = user.email,
                        name = user.name,
                        role = user.role
                    )

                    val authResponse = AuthResponse(
                        token = token,
                        refreshToken = refreshToken,
                        user = userResponse
                    )

                    call.respond(authResponse)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
                }
            }

            post("/admin/login") {
                try {
                    val loginRequest = call.receive<LoginRequest>()

                    // Verify admin credentials
                    if (!isValidAdminCredentials(loginRequest.email, loginRequest.password)) {
                        return@post call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Invalid admin credentials"))
                    }

                    val adminId = "admin_${loginRequest.email}"
                    val token = serviceConfig.jwtService.generateToken(adminId, loginRequest.email, "ADMIN")
                    val refreshToken = serviceConfig.jwtService.generateRefreshToken(adminId)

                    val userResponse = UserResponse(
                        id = adminId,
                        email = loginRequest.email,
                        name = "Admin",
                        role = "ADMIN"
                    )

                    val authResponse = AuthResponse(
                        token = token,
                        refreshToken = refreshToken,
                        user = userResponse
                    )

                    call.respond(authResponse)
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to e.message))
                }
            }
        }
    }
}

@Serializable
data class BookingRequest(
    val tourId: String,
    val date: String,
    val notes: String? = null
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class TourCreateRequest(
    val title: String,
    val description: String,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val price: Double,
    val duration: Int,
    val multimedia: List<String> = emptyList()
)

@Serializable
data class TourUpdateRequest(
    val title: String? = null,
    val description: String? = null,
    val location: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val price: Double? = null,
    val duration: Int? = null,
    val multimedia: List<String>? = null,
    val isActive: Boolean? = null
)

@Serializable
data class ModerationRequest(
    val action: String, // "approve", "reject", "flag"
    val reason: String? = null
)

@Serializable
data class PlatformStats(
    val totalUsers: Int,
    val totalTours: Int,
    val totalBookings: Int,
    val activeTours: Int,
    val pendingModeration: Int,
    val totalRevenue: Double,
    val recentBookings: Int, // Last 30 days
    val recentRevenue: Double // Last 30 days
)

@Serializable
data class UserResponse(
    val id: String,
    val email: String,
    val name: String,
    val role: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val refreshToken: String,
    val user: UserResponse
)

@Serializable
data class ErrorResponse(
    val error: String
)

// API Functions
suspend fun getTours(databaseConfig: DatabaseConfig, search: String?, location: String?, limit: Int, offset: Int): List<Tour> {
    val collection = databaseConfig.tours

    // For now, implement basic filtering - can be enhanced later with full-text search
    val filters = mutableListOf<Bson>()

    // Add search filter if provided (simple contains check)
    if (!search.isNullOrBlank()) {
        // Use MongoDB regex for case-insensitive search
        filters.add(Filters.regex("title", ".*$search.*", "i"))
    }

    // Add location filter if provided
    if (!location.isNullOrBlank()) {
        filters.add(Filters.regex("location", ".*$location.*", "i"))
    }

    // Always filter for active tours
    filters.add(Tour::isActive eq true)

    return if (filters.size == 1) {
        collection.find(filters[0]).skip(offset).limit(limit).toList()
    } else {
        collection.find(and(filters)).skip(offset).limit(limit).toList()
    }
}

suspend fun getTourById(databaseConfig: DatabaseConfig, id: String): Tour? {
    val collection = databaseConfig.tours
    return collection.find(Tour::id eq id).firstOrNull()
}

suspend fun createBooking(databaseConfig: DatabaseConfig, serviceConfig: ServiceConfig, userId: String, request: BookingRequest): Booking {
    val toursCollection = databaseConfig.tours
    val bookingsCollection = databaseConfig.bookings

    // Verify tour exists and is active
    val tour = toursCollection.find(Tour::id eq request.tourId).firstOrNull()
        ?: throw IllegalArgumentException("Tour not found")

    if (!tour.isActive) {
        throw IllegalArgumentException("Tour is not available")
    }

    // Create Stripe payment intent
    val paymentIntent = serviceConfig.stripeService.createPaymentIntent((tour.price * 100).toLong()) // Convert to cents

    // Create booking
    val booking = Booking(
        id = "", // Will be set by MongoDB
        userId = userId,
        tourId = request.tourId,
        date = request.date,
        status = "PENDING",
        paymentId = paymentIntent.id,
        notes = request.notes,
        createdAt = java.time.Instant.now().toString(),
        updatedAt = java.time.Instant.now().toString()
    )

    val result = bookingsCollection.insertOne(booking)
    val insertedId = result.insertedId?.asObjectId()?.value?.toHexString()
        ?: throw RuntimeException("Failed to create booking")

    return booking.copy(id = insertedId)
}

suspend fun getUserBookings(databaseConfig: DatabaseConfig, userId: String): List<Booking> {
    val collection = databaseConfig.bookings
    return collection.find(Booking::userId eq userId).toList()
}

suspend fun createTour(databaseConfig: DatabaseConfig, guideId: String, request: TourCreateRequest): Tour {
    val collection = databaseConfig.tours

    // Create tour
    val tour = Tour(
        id = "", // Will be set by MongoDB
        guideId = guideId,
        title = request.title,
        description = request.description,
        location = request.location,
        latitude = request.latitude,
        longitude = request.longitude,
        price = request.price,
        duration = request.duration,
        multimedia = request.multimedia,
        isActive = true,
        createdAt = java.time.Instant.now().toString(),
        updatedAt = java.time.Instant.now().toString()
    )

    val result = collection.insertOne(tour)
    val insertedId = result.insertedId?.asObjectId()?.value?.toHexString()
        ?: throw RuntimeException("Failed to create tour")

    return tour.copy(id = insertedId)
}

suspend fun updateTour(databaseConfig: DatabaseConfig, tourId: String, request: TourUpdateRequest): Tour? {
    val collection = databaseConfig.tours

    // Update tour
    val updateResult = collection.updateOne(
        Tour::id eq tourId,
        org.bson.Document("\$set", request.toBson()))
    return if (updateResult.modifiedCount > 0) {
        getTourById(databaseConfig, tourId)
    } else {
        null
    }
}

suspend fun deleteTour(databaseConfig: DatabaseConfig, tourId: String): Boolean {
    val collection = databaseConfig.tours

    // Delete tour
    val deleteResult = collection.deleteOne(Tour::id eq tourId)
    return deleteResult.deletedCount > 0
}

fun TourUpdateRequest.toBson(): org.bson.Document {
    val doc = org.bson.Document()
    if (title != null) doc["title"] = title
    if (description != null) doc["description"] = description
    if (location != null) doc["location"] = location
    if (latitude != null) doc["latitude"] = latitude
    if (longitude != null) doc["longitude"] = longitude
    if (price != null) doc["price"] = price
    if (duration != null) doc["duration"] = duration
    if (multimedia != null) doc["multimedia"] = multimedia
    if (isActive != null) doc["isActive"] = isActive
    return doc
}

suspend fun getGuideTours(databaseConfig: DatabaseConfig, guideId: String): List<Tour> {
    val collection = databaseConfig.tours
    return collection.find(Tour::guideId eq guideId).toList()
}

suspend fun isUserGuide(databaseConfig: DatabaseConfig, userId: String): Boolean {
    // TODO: Implement proper user role checking
    // For now, assume all authenticated users can be guides
    return true
}

suspend fun isUserAdmin(databaseConfig: DatabaseConfig, userId: String): Boolean {
    // TODO: Implement proper admin role checking from database
    // For now, assume no users are admins (secure by default)
    // In production, this would check a users collection with roles
    return false
}

suspend fun isTourOwner(databaseConfig: DatabaseConfig, tourId: String, guideId: String): Boolean {
    val collection = databaseConfig.tours
    val tour = collection.find(and(Tour::id eq tourId, Tour::guideId eq guideId)).firstOrNull()
    return tour != null
}

fun isValidMultimediaType(contentType: String?): Boolean {
    if (contentType == null) return false

    val validTypes = listOf(
        "image/jpeg", "image/png", "image/gif", "image/webp",
        "video/mp4", "video/avi", "video/mov", "video/quicktime"
    )

    return validTypes.contains(contentType.lowercase())
}

fun getFileExtension(fileName: String): String {
    return fileName.substringAfterLast(".", "")
}

suspend fun getUsersPaginated(databaseConfig: DatabaseConfig, limit: Int, offset: Int): List<Map<String, Any>> {
    // TODO: Implement user pagination - for now return empty list
    // This would require a users collection in the database
    return emptyList()
}

suspend fun getTotalUserCount(databaseConfig: DatabaseConfig): Int {
    // TODO: Implement user count
    return 0
}

suspend fun getToursForModeration(databaseConfig: DatabaseConfig, limit: Int, offset: Int, status: String?): List<Tour> {
    val collection = databaseConfig.tours

    // For moderation, we might want to show tours that need review
    // For now, return all tours with pagination
    val filters = mutableListOf<Bson>()

    when (status) {
        "pending" -> filters.add(Tour::isActive eq false) // Assuming inactive means pending
        "approved" -> filters.add(Tour::isActive eq true)
        // "rejected" could be a separate field in the future
    }

    return if (filters.isNotEmpty()) {
        collection.find(and(filters)).skip(offset).limit(limit).toList()
    } else {
        collection.find().skip(offset).limit(limit).toList()
    }
}

suspend fun getTotalTourCount(databaseConfig: DatabaseConfig, status: String?): Int {
    val collection = databaseConfig.tours

    return when (status) {
        "pending" -> collection.countDocuments(Tour::isActive eq false).toInt()
        "approved" -> collection.countDocuments(Tour::isActive eq true).toInt()
        else -> collection.countDocuments().toInt()
    }
}

suspend fun moderateTour(databaseConfig: DatabaseConfig, tourId: String, request: ModerationRequest): Boolean {
    val collection = databaseConfig.tours

    val update = when (request.action) {
        "approve" -> org.bson.Document("\$set", org.bson.Document("isActive", true))
        "reject" -> org.bson.Document("\$set", org.bson.Document("isActive", false))
        "flag" -> org.bson.Document("\$set", org.bson.Document("flagged", true).append("flagReason", request.reason))
        else -> return false
    }

    val result = collection.updateOne(Tour::id eq tourId, update)
    return result.modifiedCount > 0
}

suspend fun getBookingsForAdmin(databaseConfig: DatabaseConfig, limit: Int, offset: Int, status: String?): List<Booking> {
    val collection = databaseConfig.bookings

    val filters = mutableListOf<Bson>()
    if (status != null) {
        filters.add(Booking::status eq status)
    }

    return if (filters.isNotEmpty()) {
        collection.find(and(filters)).skip(offset).limit(limit).toList()
    } else {
        collection.find().skip(offset).limit(limit).toList()
    }
}

suspend fun getTotalBookingCount(databaseConfig: DatabaseConfig, status: String?): Int {
    val collection = databaseConfig.bookings

    return if (status != null) {
        collection.countDocuments(Booking::status eq status).toInt()
    } else {
        collection.countDocuments().toInt()
    }
}

suspend fun getPlatformStats(databaseConfig: DatabaseConfig): PlatformStats {
    // TODO: Implement comprehensive platform statistics
    // For now, return basic counts
    val toursCollection = databaseConfig.tours
    val bookingsCollection = databaseConfig.bookings

    val totalTours = toursCollection.countDocuments().toInt()
    val activeTours = toursCollection.countDocuments(Tour::isActive eq true).toInt()
    val totalBookings = bookingsCollection.countDocuments().toInt()

    // Calculate revenue from completed bookings
    val completedBookings = bookingsCollection.find(Booking::status eq "COMPLETED").toList()
    val totalRevenue = completedBookings.sumOf { booking ->
        // This would need to be calculated based on tour price
        // For now, return a placeholder
        0.0
    }

    return PlatformStats(
        totalUsers = 0, // TODO: Implement user count
        totalTours = totalTours,
        totalBookings = totalBookings,
        activeTours = activeTours,
        pendingModeration = totalTours - activeTours, // Simple approximation
        totalRevenue = totalRevenue,
        recentBookings = 0, // TODO: Implement date-based filtering
        recentRevenue = 0.0 // TODO: Implement date-based filtering
    )
}

fun isValidAdminCredentials(email: String, password: String): Boolean {
    // TODO: Implement proper admin credential validation
    // For now, use environment variables or a simple check
    // In production, this should check against a secure admin user store
    val adminEmail = System.getenv("ADMIN_EMAIL") ?: "admin@tourguidepro.com"
    val adminPassword = System.getenv("ADMIN_PASSWORD") ?: "admin123"

    return email == adminEmail && password == adminPassword
}
