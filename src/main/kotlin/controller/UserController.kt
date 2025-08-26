package com.zain.api.controller

import com.zain.api.model.User
import com.zain.api.repo.UserRepository

class UserController(private val repository: UserRepository) {
   suspend fun getAllUsers() = repository.getAllUsers()
    suspend fun getUserId(id: Int) = repository.getUser(id)
    suspend fun addUser(user: User) = repository.addUser(user)
    suspend fun updateUser(id: Int, user: User) = repository.updateUser(id, user)
    suspend fun deleteUser(id: Int) = repository.deleteUser(id)
}