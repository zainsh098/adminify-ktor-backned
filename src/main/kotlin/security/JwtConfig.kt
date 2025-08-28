package com.zain.api.security

import com.auth0.jwt.algorithms.Algorithm

object JwtConfig {
    val secret = System.getenv("supersecretkey") ?: error("JWT_SECRET missing")
    const val issuer = "ktor-demo"
    const val audience = "ktor-audience"
    const val realm = "ktor-realm"
    const val validityInMs = 36_000_00 * 24
    val algorithm: Algorithm = Algorithm.HMAC256(secret)

}
