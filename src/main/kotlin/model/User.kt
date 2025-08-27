package com.zain.api.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val location: String, )

@Serializable
data class UserAuth(
    val id: String? = null, // let MongoDB assign it
    val name: String,
    val email: String,
    val password: String,
)

@Serializable
data class UserResponse(
    val id: String? = null, // let MongoDB assign it
    val name: String,
    val email: String
)
