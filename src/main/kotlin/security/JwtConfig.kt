package com.zain.api.security

import com.auth0.jwt.algorithms.Algorithm

import io.github.cdimascio.dotenv.dotenv

object JwtConfig {
    private val dotenv = dotenv()

    val secret = dotenv["JWT_SECRET"] ?: error("JWT_SECRET missing in .env")
    val issuer = dotenv["JWT_ISSUER"] ?: "ktor-demo"
    val audience = dotenv["JWT_AUDIENCE"] ?: "ktor-audience"
    const val realm = "ktor-realm"
    const val validityInMs = 36_000_00 * 24

    val algorithm: Algorithm = Algorithm.HMAC256(secret)
}

