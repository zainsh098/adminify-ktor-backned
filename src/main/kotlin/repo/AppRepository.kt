package com.zain.api.repo

import com.mongodb.client.model.Updates
import com.mongodb.client.result.InsertOneResult
import com.zain.api.model.AppListResponseEntity
import com.zain.api.model.AppModel
import org.litote.kmongo.coroutine.CoroutineCollection
import org.litote.kmongo.eq
import org.litote.kmongo.pull

class AppRepository(private val collection: CoroutineCollection<AppListResponseEntity>) {


    suspend fun submitApp(appListEntity: AppListResponseEntity): InsertOneResult {
        return collection.insertOne(appListEntity)

    }

    suspend fun getAppsByUser(userID: String): List<AppListResponseEntity> {
        return collection.find(AppListResponseEntity::userID eq userID).toList()
    }


    suspend fun deleteAppByPackageID(userID: String, packageID: String): Boolean {
        val result = collection.updateOne(
            AppListResponseEntity::userID eq userID,
            Updates.pull("apps", org.bson.Document("packageID", packageID))
        )
        return result.modifiedCount > 0
    }

}