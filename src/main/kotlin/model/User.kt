package com.zain.api.model

import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId

@Serializable
data class UserEntity(
    @BsonId val id: String = ObjectId().toHexString(),
    val name: String,
    val email: String,
    val passwordHash: String,
)

@Serializable
data class UserSignupReq(
    val name: String,
    val email: String,
    val password: String,
)


@Serializable
data class UserLoginReq(
    val email: String,
    val password: String,
)



@Serializable
data class UserPublic(
    val id: String,
    val name: String,
    val email: String
)

//@Serializable
//data class AuthReponse(
//    val succss:
//    val id: String,
//    val email: String,
//    val password: String,


