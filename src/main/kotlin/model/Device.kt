package com.zain.api.model

import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId

@Serializable
data class DeviceEntity(
    @BsonId val id: String = ObjectId().toHexString(),
    val deviceId: String,
    val fcmToken: String
)

@Serializable
data class RegisterDeviceRequest(
    val deviceId: String,
    val fcmToken: String
)

@Serializable
data class SendPaymentNotificationRequest(
    val deviceId: String,
    val amount: String,
    val currency: String = "USD"
)
