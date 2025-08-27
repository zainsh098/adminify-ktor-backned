package com.zain.api.repo

import com.zain.api.database.Database
import com.zain.api.model.User
import com.zain.api.model.UserAuth
import org.litote.kmongo.eq

class AuthRepository {

    private val collection = Database.authUserCollection

    suspend fun findByEmail(email: String): UserAuth? = collection.findOne(UserAuth::email eq email)

    suspend fun signUp(user: UserAuth): UserAuth {
        collection.insertOne(user)
        return user }

}