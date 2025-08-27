package com.zain.api.controller

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.zain.api.model.UserAuth
import com.zain.api.model.UserResponse
import com.zain.api.repo.AuthRepository
import com.zain.api.security.JwtConfig
import com.zain.api.security.PasswordHasher
import java.util.*

class AuthController(private val repository: AuthRepository) {


    suspend fun signUp(user: UserAuth): UserResponse {
        val hashedPassword = PasswordHasher.hash(user.password)
        val userWithHash = user.copy(password = hashedPassword)
        val savedUser = repository.signUp(userWithHash)
        return toPublic(savedUser)
    }

    suspend fun login(email: String, password: String): String? {
        val user = repository.findByEmail(email) ?: return null
        return if (PasswordHasher.verify(password, user.password)) generateToken(user) else null
    }

    fun toPublic(userAuth: UserAuth): UserResponse {
        return UserResponse(id = userAuth.id, name = userAuth.name, email = userAuth.email)
    }


    suspend fun findByEmail(email: String): UserAuth? = repository.findByEmail(email)

    private fun generateToken(user: UserAuth): String {
        val algorithm = Algorithm.HMAC256((JwtConfig.secret))
        return JWT.create()
            .withSubject("Authentication")
            .withIssuer(JwtConfig.issuer)
            .withAudience(JwtConfig.audience)
            .withClaim("id", user.id)
            .withClaim("email", user.email)
            .withExpiresAt(Date(System.currentTimeMillis() + JwtConfig.validityInMs))
            .sign(algorithm)


    }
}