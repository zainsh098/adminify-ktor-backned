package com.zain.api.notification.NotificationHelper

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.TopicManagementResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.io.File
import java.io.FileInputStream
import java.security.KeyFactory
import java.security.interfaces.RSAPrivateKey
import java.security.spec.PKCS8EncodedKeySpec
import java.util.*

/* ------------------ Data Models ------------------ */

@Serializable
data class FcmMessage(val message: Message)

@Serializable
data class Message(val token: String, val notification: Notification)

@Serializable
data class Notification(val title: String, val body: String)

@Serializable
data class TopicFcmMessage(val message: TopicMessageContent)

@Serializable
data class TopicMessageContent(val topic: String, val notification: Notification)

@Serializable
data class TopicManagementResult(
    val successCount: Int,
    val failureCount: Int,
    val errors: List<String>
)

/* ------------------ Initialize Firebase Admin ------------------ */

fun initializeFirebaseAdmin(serviceAccountPath: String) {
    val serviceAccount = FileInputStream(serviceAccountPath)

    val options = FirebaseOptions.builder()
        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
        .build()

    if (FirebaseApp.getApps().isEmpty()) {
        FirebaseApp.initializeApp(options)
        println("✅ Firebase Admin initialized")
    }
}

/* ------------------ Subscribe Devices to Topic ------------------ */

suspend fun subscribeToTopicWithAdminSDK(
    topic: String,
    tokens: List<String>
): TopicManagementResult {
    return try {
        val response: TopicManagementResponse = FirebaseMessaging.getInstance()
            .subscribeToTopicAsync(tokens, topic)
            .get() // Block until complete

        TopicManagementResult(
            successCount = response.successCount,
            failureCount = response.failureCount,
            errors = response.errors.map { it.reason }
        )
    } catch (e: Exception) {
        TopicManagementResult(
            successCount = 0,
            failureCount = tokens.size,
            errors = listOf(e.message ?: "Unknown error")
        )
    }
}

/* ------------------ Send Notification to Device ------------------ */

suspend fun sendFcmNotification(
    accessToken: String,
    projectId: String,
    deviceToken: String,
    title: String,
    body: String
) {
    val client = HttpClient(CIO)
    val payload = FcmMessage(
        Message(
            token = deviceToken,
            notification = Notification(title, body)
        )
    )

    val response: HttpResponse = client.post("https://fcm.googleapis.com/v1/projects/$projectId/messages:send") {
        header(HttpHeaders.Authorization, "Bearer $accessToken")
        header(HttpHeaders.ContentType, ContentType.Application.Json)
        setBody(Json.encodeToString(FcmMessage.serializer(), payload))
    }

    println("FCM Device Response: ${response.status}")
    println(response.bodyAsText())

    client.close()
}

/* ------------------ Send Notification to Topic ------------------ */
suspend fun sendFcmNotificationToTopic(
    accessToken: String,
    projectId: String,
    topic: String,
    title: String,
    body: String,
    data: Map<String, String> = emptyMap() // 👈 added data param
) {
    val client = HttpClient(CIO)

    val payload = buildJsonObject {
        putJsonObject("message") {
            put("topic", topic)
            putJsonObject("notification") {
                put("title", title)
                put("body", body)
            }
            if (data.isNotEmpty()) {
                putJsonObject("data") {
                    data.forEach { (key, value) ->
                        put(key, value)
                    }
                }
            }
        }
    }

    val response: HttpResponse = client.post("https://fcm.googleapis.com/v1/projects/$projectId/messages:send") {
        header(HttpHeaders.Authorization, "Bearer $accessToken")
        header(HttpHeaders.ContentType, ContentType.Application.Json)
        setBody(payload.toString()) // sending full payload including data
    }

    println("FCM Topic Response: ${response.status}")
    println(response.bodyAsText())

    client.close()
}

/* ------------------ Generate Access Token ------------------ */

suspend fun getAccessToken(serviceAccountPath: String): String {
    val json = File(serviceAccountPath).readText()
    val obj = Json.parseToJsonElement(json).jsonObject
    val clientEmail = obj["client_email"]!!.jsonPrimitive.content
    val privateKey = obj["private_key"]!!.jsonPrimitive.content

    val now = System.currentTimeMillis() / 1000
    val jwt = JWT.create()
        .withIssuer(clientEmail)
        .withAudience("https://oauth2.googleapis.com/token")
        .withClaim("scope", "https://www.googleapis.com/auth/firebase.messaging")
        .withIssuedAt(Date(now * 1000))
        .withExpiresAt(Date((now + 3600) * 1000))
        .sign(Algorithm.RSA256(null, privateKey.toRSAPrivateKey()))

    val client = HttpClient(CIO)
    val response: String = client.post("https://oauth2.googleapis.com/token") {
        header("Content-Type", "application/x-www-form-urlencoded")
        setBody("grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer&assertion=$jwt")
    }.body()
    client.close()

    return Json.parseToJsonElement(response).jsonObject["access_token"]!!.jsonPrimitive.content
}

/* ------------------ PEM → RSA Key ------------------ */

fun String.toRSAPrivateKey(): RSAPrivateKey {
    val privateKeyPem = this
        .replace("-----BEGIN PRIVATE KEY-----", "")
        .replace("-----END PRIVATE KEY-----", "")
        .replace("\\s".toRegex(), "")

    val keyBytes = Base64.getDecoder().decode(privateKeyPem)
    val spec = PKCS8EncodedKeySpec(keyBytes)
    val kf = KeyFactory.getInstance("RSA")
    return kf.generatePrivate(spec) as RSAPrivateKey
}
