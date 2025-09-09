package com.zain.api.repo

import com.mongodb.client.model.Updates
import com.mongodb.client.result.UpdateResult
import com.zain.api.model.AppListResponseEntity
import org.litote.kmongo.and
import org.litote.kmongo.coroutine.CoroutineCollection
import org.litote.kmongo.eq
import org.litote.kmongo.push
import org.litote.kmongo.upsert

class AppRepository(private val collection: CoroutineCollection<AppListResponseEntity>) {


    suspend fun submitApp(appListEntity: AppListResponseEntity): UpdateResult {
        val apps = appListEntity.apps?.firstOrNull() ?: return UpdateResult.acknowledged(0, 0, null)
        return collection.updateOne(
            filter = and(
                AppListResponseEntity::userID eq appListEntity.userID,
                AppListResponseEntity::packageName eq appListEntity.packageName
            ),
            update = push(AppListResponseEntity::apps, apps),
            options = upsert()
        )
    }

    suspend fun getAppsByUser(userID: String): List<AppListResponseEntity> {
        val entities = collection.find(AppListResponseEntity::userID eq userID).toList()

        // Force convert dynamic field values to string
        return entities.map { entity ->
            entity.copy(
                apps = entity.apps?.map { app ->
                    app.copy(
                        dynamicFields = app.dynamicFields?.map { df ->
                            df.copy(value = df.value?.toString()) // 🔑 convert to string
                        }
                    )
                }
            )
        }
    }


    suspend fun getAppsByPackageID(packageID: String): List<AppListResponseEntity> {
        return collection.find(AppListResponseEntity::packageName eq packageID).toList()
    }


    suspend fun deleteAppByPackageID(userID: String, packageID: String): Boolean {
        val result = collection.updateOne(
            AppListResponseEntity::userID eq userID,
            Updates.pull("apps", org.bson.Document("packageID", packageID))
        )
        println("Delete debug => userID=$userID, packageID=$packageID, matched=${result.matchedCount}, modified=${result.modifiedCount}")
        return result.modifiedCount > 0
    }

    suspend fun deleteParentByPackageName(userID: String, packageName: String): Boolean {
        val result = collection.deleteOne(
            and(
                AppListResponseEntity::userID eq userID,
                AppListResponseEntity::packageName eq packageName
            )
        )
        return result.deletedCount > 0
    }

}