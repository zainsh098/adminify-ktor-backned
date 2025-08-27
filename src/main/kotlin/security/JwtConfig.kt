package com.zain.api.security

object JwtConfig {
    const val secret = "supersecretkey"
    const val issuer = "ktor-demo"
    const val audience = "ktor-audience"
    const val realm = "ktor-realm"
    const val validityInMs = 36_000_00 * 24
}
