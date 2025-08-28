package com.zain.api.security

import org.mindrot.jbcrypt.BCrypt

object PasswordHasher {
    fun hash(password: String): String = BCrypt.hashpw(password, BCrypt.gensalt())
    fun verify(password: String, hashString: String): Boolean = BCrypt.checkpw(password, hashString)
}
