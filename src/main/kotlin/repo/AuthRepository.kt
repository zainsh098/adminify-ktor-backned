package com.zain.api.repo


import com.zain.api.database.Database
import com.zain.api.model.UserEntity
import org.litote.kmongo.eq

class AuthRepository {
    suspend fun findByEmail(email: String): UserEntity? =
        Database.users.findOne(UserEntity::email eq email)

    suspend fun insert(user: UserEntity): UserEntity {
        Database.users.insertOne(user)
        return user
    }
}