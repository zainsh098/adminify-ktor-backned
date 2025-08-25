package com.zain.api.controller

import com.zain.api.model.User
import com.zain.api.repo.UserRepository

class UserController(private val repository: UserRepository) {
    fun getAllUsers() = repository.getAllUsers()
    fun getUserId(id: Int) = repository.getUser(id)
    fun addUser(user: User) = repository.addUser(user)
    fun updateUser(id: Int, user: User) = repository.updateUser(id, user)
    fun deleteUser(id: Int) = repository.deleteUser(id)
}