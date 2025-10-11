package com.tourguidepro.backend.api

import com.tourguidepro.backend.auth.JwtService
import com.tourguidepro.backend.payments.StripeService
import com.tourguidepro.backend.storage.S3Service
import com.tourguidepro.backend.email.SendGridService
import com.tourguidepro.backend.notifications.FirebaseService
import io.ktor.server.application.*
import io.ktor.server.routing.*
import org.litote.kmongo.KMongo
import org.litote.kmongo.getCollection
import com.tourguidepro.shared.models.User
import com.tourguidepro.shared.models.Tour
import com.tourguidepro.shared.models.Booking
import com.tourguidepro.shared.models.Location
import io.github.cdimascio.dotenv.dotenv

class DatabaseConfig {
    private val dotenv = dotenv()
    private val connectionString = dotenv["DATABASE_URL"] ?: "mongodb://localhost:27017/tourguidepro"
    val client = KMongo.createClient(connectionString)
    val database = client.getDatabase("tourguidepro")

    val users = database.getCollection<User>("users")
    val tours = database.getCollection<Tour>("tours")
    val bookings = database.getCollection<Booking>("bookings")
    val locations = database.getCollection<Location>("locations")
}

class ServiceConfig(database: DatabaseConfig, dotenv: io.github.cdimascio.dotenv.Dotenv) {
    val jwtSecret = dotenv["JWT_SECRET"] ?: "default-secret-change-in-production"
    val jwtService = JwtService(jwtSecret)

    val stripeSecretKey = dotenv["STRIPE_SECRET_KEY"] ?: "sk_test_default"
    val stripeService = StripeService(stripeSecretKey)

    val awsAccessKey = dotenv["AWS_ACCESS_KEY_ID"] ?: ""
    val awsSecretKey = dotenv["AWS_SECRET_ACCESS_KEY"] ?: ""
    val awsRegion = dotenv["AWS_REGION"] ?: "us-east-1"
    val s3Bucket = dotenv["AWS_S3_BUCKET"] ?: "tourguide-pro-media"
    val s3Service = S3Service(awsAccessKey, awsSecretKey, awsRegion, s3Bucket)

    val sendGridApiKey = dotenv["SENDGRID_API_KEY"] ?: ""
    val sendGridService = SendGridService(sendGridApiKey)

    val firebaseServiceAccountKey = dotenv["FIREBASE_SERVICE_ACCOUNT_KEY_PATH"] ?: ""
    val firebaseService: FirebaseService? = if (firebaseServiceAccountKey.isNotBlank()) {
        try {
            FirebaseService(firebaseServiceAccountKey)
        } catch (e: Exception) {
            println("Warning: Failed to initialize Firebase service: ${e.message}")
            null
        }
    } else {
        println("Warning: Firebase service account key not configured")
        null
    }
}
