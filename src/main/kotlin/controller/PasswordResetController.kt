package com.zain.api.controller

import com.zain.api.model.ApiResponse
import com.zain.api.model.password.ForgotPasswordRequest
import com.zain.api.model.password.PasswordResetRequest
import com.zain.api.service.PasswordResetService
import io.github.cdimascio.dotenv.dotenv
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*



class PasswordResetController(
    private val passwordResetService: PasswordResetService
) {
    private val dotenv = dotenv()
    private val devMode: Boolean = dotenv["DEV_MODE"] == "true"

    suspend fun handleForgotPassword(call: ApplicationCall) {
        val req = call.receive<ForgotPasswordRequest>()
        val otp = passwordResetService.requestResent(req.email)

        if (otp != null && devMode) {
            // Dev mode → return OTP directly
            call.respond(
                HttpStatusCode.OK,
                ApiResponse(success = true, message = "OTP generated (DEV)", data = mapOf("otp" to otp))
            )
            return
        }

        // Always return generic message to prevent email enumeration
        call.respond(
            HttpStatusCode.OK,
            ApiResponse(success = true, message = "If that email exists, we sent a reset code.", data = null)
        )
    }

    suspend fun handleResetPassword(call: ApplicationCall) {
        val req = call.receive<PasswordResetRequest>()

        // Validation: OTP format
        val otpOk = req.otp.length == 6 && req.otp.all { it.isDigit() }
        if (!otpOk) {
            call.respond(HttpStatusCode.BadRequest, ApiResponse(false, "Invalid OTP format", data = null))
            return
        }

        // Call service
        val updated = passwordResetService.resetPassword(req.email, req.otp, req.password)
        if (!updated) {
            call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse(false, "Invalid or expired OTP, or weak password", data = null)
            )
            return
        }

        call.respond(HttpStatusCode.OK, ApiResponse(true, "Password updated successfully", data = null))
    }
}
