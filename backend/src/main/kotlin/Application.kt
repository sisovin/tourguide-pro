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

fun main() {
    val dotenv = dotenv()
    val jwtSecret = dotenv["JWT_SECRET"] ?: "default-secret-change-in-production"
    val jwtService = JwtService(jwtSecret)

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
                verifier(jwtService.algorithm, "tourguide-pro-backend")
                validate { credential ->
                    if (credential.payload.subject != null) {
                        JWTPrincipal(credential.payload)
                    } else {
                        null
                    }
                }
            }
        }

        configureRouting(jwtService)
        configureDatabase()
        configureAuthentication(jwtService)
    }.start(wait = true)
}

fun Application.configureRouting(jwtService: JwtService) {
    // TODO: Implement routing
}

fun Application.configureDatabase() {
    // TODO: Implement database configuration
}

fun Application.configureAuthentication(jwtService: JwtService) {
    // TODO: Implement authentication routes
}
