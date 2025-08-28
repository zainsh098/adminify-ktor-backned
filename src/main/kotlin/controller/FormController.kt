package com.zain.api.controller

import com.zain.api.model.ApiResponse
import com.zain.api.model.AppListResponse
import com.zain.api.model.form.FormEntity
import com.zain.api.model.form.FormIn
import com.zain.api.repo.FormRepository

class FormController(private val repository: FormRepository) {


    suspend fun insertForm(formIn: FormIn, userID: String): ApiResponse<FormEntity> {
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
            ApiResponse(success = true, message = "Form created successfully", data =form)
        } else {
            ApiResponse(success = false, message = "Form could not be created")
        }
    }

    suspend fun getFormByUser(userID: String): List<FormEntity> {
        return repository.getFormsByUsers(userID)
    }


}