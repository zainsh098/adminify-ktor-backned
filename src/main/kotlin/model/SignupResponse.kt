package com.zain.api.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    val success: Boolean,
    val user: UserResponse,
    val token: String,
)
