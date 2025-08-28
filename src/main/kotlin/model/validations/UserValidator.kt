package com.zain.api.model.validations

import com.zain.api.model.UserEntity


object UserValidator {
    fun validate(user: UserEntity) {
        if (user.name.isBlank()) {
            throw ValidationException("Name cannot be Empty")
        }
        if (!user.email.contains("@") || !user.email.contains(".")) {
            throw ValidationException("Email format is not Valid !")
        }
        if (user.id <= 0.toString()) {
            throw ValidationException("ID must be greater than the 0 ")
        }
    }
}

class ValidationException(message: String) : RuntimeException(message)