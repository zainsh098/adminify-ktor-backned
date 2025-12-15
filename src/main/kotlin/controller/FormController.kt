package com.zain.api.controller

import com.zain.api.model.ApiResponse
import com.zain.api.model.form.FormEntity
import com.zain.api.model.form.FormIn
import com.zain.api.notification.NotificationHelper.sendFcmNotification
import com.zain.api.notification.NotificationHelper.sendFcmNotificationToTopic
import com.zain.api.notification.NotificationHelper.subscribeToTopicWithAdminSDK
import com.zain.api.repo.FormRepository


class FormController(
    private val repository: FormRepository,
    private val fcmProjectId: String,
    private val fcmAccessToken: String
) {

    suspend fun insertForm(formIn: FormIn, userID: String, userDeviceToken: String): ApiResponse<FormEntity> {
        val title = formIn.title
        val description = formIn.description

        require(title.isNotBlank() && description.isNotBlank()) {
            "Please Enter title & Description"
        }

        val form = FormEntity(
            userId = userID,
            title = title,
            description = description,
        )
        val result = repository.insert(form)

        return if (result.wasAcknowledged() && result.insertedId != null) {
            // Send FCM notification after successful insert
            if (userDeviceToken.isNotBlank()) {
                sendFcmNotification(
                    accessToken = fcmAccessToken,
                    projectId = fcmProjectId,
                    deviceToken = userDeviceToken,
                    title = "Zain We have a Notification",
                    body = "Zain Your form '${form.title}' has been created successfully!"
                )
            }

            ApiResponse(success = true, message = "Form created successfully", data = form)
        } else {
            ApiResponse(success = false, message = "Form could not be created")
        }
    }

    suspend fun getFormByUser(userID: String): List<FormEntity> {
        return repository.getFormsByUsers(userID)
    }

    suspend fun subscribeDeviceToTopic(deviceToken: String, topic: String): ApiResponse<String> {
        return try {
            if (deviceToken.isBlank()) {
                return ApiResponse(success = false, message = "Device token is required")
            }

            // 1. Subscribe the device to the topic using Firebase Admin SDK
            val result = subscribeToTopicWithAdminSDK(
                topic = topic,
                tokens = listOf(deviceToken)
            )

            if (result.failureCount > 0) {
                return ApiResponse(
                    success = false,
                    message = "Failed to subscribe: ${result.errors.joinToString()}"
                )
            }

            // 2. Send a test notification to that topic (using HTTP v1)
            sendFcmNotificationToTopic(
                accessToken = fcmAccessToken,
                projectId = fcmProjectId,
                topic = topic,
                title = "Welcome to $topic",
                body = "You have successfully subscribed to $topic!"
            )

            ApiResponse(success = true, message = "✅ Subscribed & test notification sent to topic: $topic")
        } catch (e: Exception) {
            ApiResponse(success = false, message = "❌ Subscription failed: ${e.message}")
        }
    }
    suspend fun sendMessageToTopic(
        topic: String,
        title: String,
        body: String
    ): ApiResponse<String> {
        return try {
            val data = mapOf(
                "type" to "form_created",
                "topic" to topic,
                "extraInfo" to "This is some custom data"
            )

            sendFcmNotificationToTopic(
                accessToken = fcmAccessToken,
                projectId = fcmProjectId,
                topic = topic,
                title = title,
                body = body,
                data = data // 👈 send data payload here
            )

            ApiResponse(success = true, message = "✅ Message sent to topic: $topic with data")
        } catch (e: Exception) {
            ApiResponse(success = false, message = "❌ Failed to send message: ${e.message}")
        }
    }




}
