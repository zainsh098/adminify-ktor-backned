package com.zain.api.repo

import com.zain.api.model.User

class UserRepository {

    private val users = mutableListOf<User>()
    private var nextId = 1

    fun getAllUsers(): List<User> = users
    fun addUser(user: User): User {
        val newUser = user.copy(id = nextId++)
        users.add(newUser)
        return newUser
    }
    fun getUser(id: Int) {
        users.find { it.id == id }
    }
    fun updateUser(id: Int, user: User): User? {
        val index = users.indexOfFirst { it.id == id }
        return if (index != -1) {
            val updatedUser = user.copy(id = id) // keep ID from path
            users[index] = updatedUser
            updatedUser
        } else {
            null
        }
    }


    fun deleteUser(id: Int): Boolean {
        return users.removeIf { it.id == id }
    }

}