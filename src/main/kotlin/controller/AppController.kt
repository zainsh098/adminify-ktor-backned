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

        require(!packageID.isNullOrBlank() && !appName.isNullOrBlank())
        {
            "Package ID & App Name is Mandatory"
        }
        val apps = AppModel(
            packageID = packageID,
            appName = appName,
            iconUrl = iconURL,
            promo = promo, adSettings = addSettings,
            dynamicFields = dynamicField
        )
        val applistEntity = AppListResponseEntity(
            packageName = packageID,
            apps = listOf(apps),
            userID = userID
        )

        val result = appRepository.submitApp(appListEntity = applistEntity)
        return if (result.wasAcknowledged() && result.insertedId !== null) {
            ApiResponse(success = true, message = "Your App is Submitted Succesfully", data = applistEntity)
        } else {
            ApiResponse(success = false, message = "App Submission UnsucessFull", data = applistEntity)
        }
    }


    suspend fun getAppsByUser(userID: String): List<AppListResponseEntity> {
        return appRepository.getAppsByUser(userID)

    }


    suspend fun deleteAppByPackageID(packageID: String, userID: String): Boolean {
        return appRepository.deleteAppByPackageID(userID = userID, packageID = packageID)
    }


}