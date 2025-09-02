package com.zain.api.service

import com.zain.api.database.Database
import com.zain.api.model.UserEntity
import com.zain.api.model.password.PasswordResetToken
import io.github.cdimascio.dotenv.dotenv
import org.litote.kmongo.combine
import org.litote.kmongo.eq
import org.litote.kmongo.inc
import org.litote.kmongo.setValue
import org.mindrot.jbcrypt.BCrypt

object PasswordResetService {

    private const val OTP_TTL_MS = 10 * 60 * 1000L // 10 minutes
    private const val MAX_ATTEMPTS = 5

    private  val dotenv= dotenv()
    // Pick from env or default to false
    private val devMode: Boolean = dotenv["DEV_MODE"] == "true"

    private fun generateOTP(): String = (100000..999999).random().toString()

    private fun isStrongPassword(pwd: String): Boolean {
        // At least 8 chars, one letter, one digit (tweak as you like)
        val regex = Regex("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@\$!%*?&]{8,}$")
        return regex.matches(pwd)
    }

    suspend fun requestResent(emailRaw: String): String? {
        val email = emailRaw.trim().lowercase()

        // Check if user exists, otherwise return null
        val user = Database.users.findOne(UserEntity::email eq email) ?: return null

        // Generate OTP + hash
        val otp = generateOTP()
        val otpHash = BCrypt.hashpw(otp, BCrypt.gensalt())
        val expiresAt = System.currentTimeMillis() + OTP_TTL_MS

        // Replace old token for this email
        Database.resetTokens.deleteMany(PasswordResetToken::email eq email)
        Database.resetTokens.insertOne(
            PasswordResetToken(
                email = email,
                otpHash = otpHash,
                expiresAtMs = expiresAt,
                consumed = false,
                attempts = 0
            )
        )

        if (devMode) {
            println("🔑 [DEV MODE] OTP for $email = $otp")
            return otp // helpful for Postman testing
        }

        // In prod: send email instead
        EmailService.passwordResetEmail(email, otp)
        return null // don’t expose OTP in prod
    }

    suspend fun resetPassword(emailRaw: String, otp: String, newPassword: String): Boolean {
        val email = emailRaw.trim().lowercase()

        val token = Database.resetTokens.findOne(PasswordResetToken::email eq email)
            ?: return false

        if (token.consumed || System.currentTimeMillis() > token.expiresAtMs || token.attempts >= MAX_ATTEMPTS) {
            return false
        }

        // Verify OTP
        val matches = BCrypt.checkpw(otp, token.otpHash)
        if (!matches) {
            Database.resetTokens.updateOne(
                PasswordResetToken::email eq email,
                inc(PasswordResetToken::attempts, 1)
            )
            return false
        }

        // Validate password strength (only in prod)
        if (!devMode && !isStrongPassword(newPassword)) return false

        // Update user password
        val newHash = BCrypt.hashpw(newPassword, BCrypt.gensalt())
        val updated = Database.users.updateOne(
            UserEntity::email eq email,
            setValue(UserEntity::passwordHash, newHash)
        )
        if (updated.matchedCount == 0L) return false

        // Mark token consumed
        Database.resetTokens.updateOne(
            PasswordResetToken::email eq email,
            combine(
                setValue(PasswordResetToken::consumed, true),
                setValue(PasswordResetToken::attempts, token.attempts + 1)
            )
        )
        return true
    }
}
