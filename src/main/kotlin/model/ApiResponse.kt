package com.zain.api.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)


@Serializable
data class AuthResponse(
    val success: Boolean,
    val user: UserPublic,
    val token: String,
)