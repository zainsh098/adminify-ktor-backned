package com.zain.api.repo

import com.zain.api.database.Database
import org.litote.kmongo.coroutine.CoroutineCollection
import org.litote.kmongo.eq

class UserRepository {

//    private val users = mutableListOf<User>()
//    private var nextId = 1

//    private val users: CoroutineCollection<User> = Database.userCollection
//
//
//    suspend fun getAllUsers(): List<User> = users.find().toList()
//    suspend fun addUser(user: User): User {
//        users.insertOne(user)
//        return user;
//    }
//    suspend fun getUser(id: Int): User? = users.findOne(User::id eq id)
//
//    suspend fun updateUser(id: Int, user: User): User? {
//        val updatedUser = user.copy(id = id)
//        val result = users.replaceOne(User::id eq id, updatedUser)
//        return if (result.matchedCount == 1L) updatedUser else null
//    }
//
//    suspend fun deleteUser(id: Int): Boolean {
//        val result = users.deleteOne(User::id eq id)
//        return result.deletedCount == 1L
//    }

}