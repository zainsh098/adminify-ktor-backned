package com.zain.api.model.password

import kotlinx.serialization.Serializable


// forgot passowrd requst
@Serializable
data class ForgotPasswordRequest(val email: String)

// reset passowrd request

@Serializable
data class PasswordResetRequest(
    val otp: String,
    val email: String,
    val password: String
)


// passwordReset Token
@Serializable
data class PasswordResetToken(
    val id: String? = null,
    val email: String,
    val otpHash: String,          // store hashed OTP (BCrypt)
    val expiresAtMs: Long,        // epoch millis
    val attempts: Int = 0,        // throttle brute-force
    val consumed: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)
