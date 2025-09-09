package com.zain.api.controller

import com.zain.api.model.ApiResponse
import com.zain.api.model.AppListResponseEntity
import com.zain.api.model.AppModel
import com.zain.api.repo.AppRepository

class AppController(private val appRepository: AppRepository) {


    suspend fun submitApp(appModel: AppModel, userID: String): ApiResponse<AppListResponseEntity> {
        val packageID = appModel.packageID
        val appName = appModel.appName
        val iconURL = appModel.iconUrl
        val promo = appModel.promo
        val addSettings = appModel.adSettings
        val dynamicField = appModel.dynamicFields

        require(!packageID.isNullOrBlank() && !appName.isNullOrBlank()) {
            "Package ID & App Name is Mandatory"
        }

        val app = AppModel(
            packageID = packageID,
            appName = appName,
            iconUrl = iconURL,
            promo = promo,
            adSettings = addSettings,
            dynamicFields = dynamicField
        )

        val parentPackage = packageID.substringBeforeLast(".") // e.g., "com.zain.dev"

        val appListEntity = AppListResponseEntity(
            packageName = parentPackage, // ✅ save correct parent package
            apps = listOf(app),
            userID = userID
        )
        val result = appRepository.submitApp(appListEntity)

        return if (result.wasAcknowledged()) {
            val message = when {
                result.upsertedId != null -> "Your App is Submitted Successfully (New Doc Created)"
                result.modifiedCount > 0 -> "Your App is Submitted Successfully (Updated Existing)"
                else -> "No changes made"
            }

            ApiResponse(
                success = true,
                message = message,
                data = appListEntity
            )
        } else {
            ApiResponse(
                success = false,
                message = "App Submission Unsuccessful",
                data = appListEntity
            )
        }
    }

    suspend fun getAppsByUser(userID: String): List<AppListResponseEntity> {
        return appRepository.getAppsByUser(userID)
    }

    suspend fun deleteAppByPackageID(packageID: String, userID: String): ApiResponse<Boolean> {
        val result = appRepository.deleteAppByPackageID(packageID = packageID, userID = userID)

        return if (result) {
            ApiResponse(
                success = true,
                message = "Your App is Deleted Successfully: $packageID",
                data = result
            )
        } else {
            ApiResponse(
                success = false,
                message = "App not found: $packageID",
                data = result
            )
        }
    }


    suspend fun deleteParentByPackageName(packageName: String, userID: String): Boolean {
        val result = appRepository.deleteParentByPackageName(userID = userID, packageName = packageName)

        if (result) {
            ApiResponse(success = true, message = "Your App is Deleted SuccessFully ${packageName}", data = result)
        } else {
            ApiResponse(success = true, message = "Your App is Deleted SuccessFully ${packageName}", data = result)

        }
        return result
    }


    suspend fun getAppsByPackageID(packageID: String): ApiResponse<List<AppListResponseEntity>> {
        val result = appRepository.getAppsByPackageID(packageID)

        return if (result.isNotEmpty()) {
            ApiResponse(
                success = true,
                message = "Found ${result.size} app(s) for package ID '$packageID'.",
                data = result
            )
        } else {
            ApiResponse(
                success = false,
                message = "No apps found for package ID '$packageID'.",
                data = result
            )
        }
    }

}