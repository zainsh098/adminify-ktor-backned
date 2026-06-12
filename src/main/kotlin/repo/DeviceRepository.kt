package com.zain.api.repo

import com.mongodb.client.model.ReplaceOptions
import com.zain.api.database.Database
import com.zain.api.model.DeviceEntity
import org.litote.kmongo.eq

class DeviceRepository {
    private val collection = Database.devices

    suspend fun saveOrUpdateDevice(deviceId: String, fcmToken: String): Boolean {
        val device = DeviceEntity(deviceId = deviceId, fcmToken = fcmToken)
        val result = collection.replaceOne(
            DeviceEntity::deviceId eq deviceId,
            device,
            ReplaceOptions().upsert(true)
        )
        return result.wasAcknowledged()
    }

    suspend fun getDeviceById(deviceId: String): DeviceEntity? {
        return collection.findOne(DeviceEntity::deviceId eq deviceId)
    }
}
