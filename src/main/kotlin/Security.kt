package com.zain.api

import com.auth0.jwt.JWT
import com.zain.api.security.JwtConfig
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.respond


fun Application.configureSecurity() {
    install(Authentication)
    { jwt {
            realm = JwtConfig.realm
            verifier(
                JWT.require(JwtConfig.algorithm)
                    .withIssuer(JwtConfig.issuer)
                    .withAudience(JwtConfig.audience)
                    .build()
            )

        validate { cred ->
                val sub = cred.payload.subject
                if (sub.isNullOrBlank()) null else JWTPrincipal(cred.payload)

            }
            challenge { defaultScheme, realm ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf(
                        "success" to "false",
                        "message" to "Access denied. Please login with a valid token."
                    )
                )
            }
        }
    }
}