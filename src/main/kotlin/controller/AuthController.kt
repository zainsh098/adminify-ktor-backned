package com.zain.api.controller

import com.auth0.jwt.JWT
import com.zain.api.model.*
import com.zain.api.repo.AuthRepository
import com.zain.api.security.JwtConfig
import com.zain.api.security.PasswordHasher
import java.util.*

class AuthController(private val repository: AuthRepository) {


    fun toPublic(u: UserEntity): UserPublic {
        return UserPublic(id = u.id, name = u.name, email = u.email)
    }

    suspend fun signUp(req: UserSignupReq): AuthResponse {
        val name = req.name.trim()
        val email = req.email.trim().lowercase()
        val pas = req.password

        require(name.isNotBlank() && email.isNotBlank() && pas.isNotBlank())
        {
            "Name, email, password are required"
        }

        if (repository.findByEmail(email) != null) {
            throw IllegalArgumentException("Email Already Exist")
        }
        else{

            val user = UserEntity(
                name = name,
                email = email,
                passwordHash = PasswordHasher.hash(pas)
            )
            val saved = repository.insert(user)

            val token = generateToken(saved.id, saved.email)
            return AuthResponse(success = true, user = toPublic(saved), token = token)

        }
    }

    suspend fun login(req: UserLoginReq): AuthResponse {
        val email = req.email.trim().lowercase()
        val pass = req.password

        val user = repository.findByEmail(email) ?: throw IllegalArgumentException("Invalid credentials")
        if (!PasswordHasher.verify(pass, user.passwordHash)) throw IllegalArgumentException("Password Is Not Valid")

        val token = generateToken(user.id, user.email)
        return AuthResponse(success = true, user = toPublic(user), token = token)
    }


    private fun generateToken(userID: String, email: String): String {
        return JWT.create()
            .withSubject(userID)
            .withIssuer(JwtConfig.issuer)
            .withAudience(JwtConfig.audience)
            .withClaim("email", email)
            .withClaim(userID,userID)
            .withExpiresAt(Date(System.currentTimeMillis() + JwtConfig.validityInMs))
            .sign(JwtConfig.algorithm)
    }
}