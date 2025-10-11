package com.tourguidepro.backend.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import com.auth0.jwt.interfaces.DecodedJWT
import com.auth0.jwt.JWTVerifier
import java.util.*

class JwtService(private val secret: String) {
    private val algorithm = Algorithm.HMAC256(secret)
    private val issuer = "tourguide-pro-backend"
    private val audience = "tourguide-pro-users"

    fun generateToken(userId: String, email: String, role: String): String {
        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withSubject(userId)
            .withClaim("email", email)
            .withClaim("role", role)
            .withExpiresAt(Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000)) // 24 hours
            .sign(algorithm)
    }

    fun generateRefreshToken(userId: String): String {
        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withSubject(userId)
            .withExpiresAt(Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000)) // 7 days
            .sign(algorithm)
    }

    fun verifyToken(token: String): DecodedJWT? {
        return try {
            val verifier = JWT.require(algorithm)
                .withIssuer(issuer)
                .withAudience(audience)
                .build()
            verifier.verify(token)
        } catch (e: JWTVerificationException) {
            null
        }
    }

    fun getUserIdFromToken(token: String): String? {
        return verifyToken(token)?.subject
    }

    fun getEmailFromToken(token: String): String? {
        return verifyToken(token)?.getClaim("email")?.asString()
    }

    fun getRoleFromToken(token: String): String? {
        return verifyToken(token)?.getClaim("role")?.asString()
    }

    fun getVerifier(): JWTVerifier {
        return JWT.require(algorithm)
            .withIssuer(issuer)
            .withAudience(audience)
            .build()
    }
}
