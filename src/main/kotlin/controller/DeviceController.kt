package com.zain.api.controller

import com.zain.api.model.RegisterDeviceRequest
import com.zain.api.model.SendPaymentNotificationRequest
import com.zain.api.notification.NotificationHelper.sendFcmNotification
import com.zain.api.repo.DeviceRepository
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*

class DeviceController(
    private val repository: DeviceRepository,
    private val fcmProjectId: String,
    private val fcmAccessToken: String
) {
    suspend fun registerDevice(call: ApplicationCall) {
        val request = call.receive<RegisterDeviceRequest>()
        val success = repository.saveOrUpdateDevice(request.deviceId, request.fcmToken)
        if (success) {
            call.respond(HttpStatusCode.OK, mapOf("message" to "Device registered successfully"))
        } else {
            call.respond(HttpStatusCode.InternalServerError, mapOf("message" to "Failed to register device"))
        }
    }

    suspend fun sendPaymentNotification(call: ApplicationCall) {
        val request = call.receive<SendPaymentNotificationRequest>()
        val device = repository.getDeviceById(request.deviceId)

        if (device == null) {
            call.respond(HttpStatusCode.NotFound, mapOf("message" to "Device not found"))
            return
        }

        try {
            sendFcmNotification(
                accessToken = fcmAccessToken,
                projectId = fcmProjectId,
                deviceToken = device.fcmToken,
                title = "Payment Successful",
                body = "Your payment of ${request.amount} ${request.currency} was successful!"
            )
            call.respond(HttpStatusCode.OK, mapOf("message" to "Notification sent successfully"))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.InternalServerError, mapOf("message" to "Failed to send notification: ${e.message}"))
        }
    }
}
