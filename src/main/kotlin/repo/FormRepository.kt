package com.zain.api.repo

import com.mongodb.client.result.InsertOneResult
import com.zain.api.model.form.FormEntity
import org.litote.kmongo.coroutine.CoroutineCollection
import org.litote.kmongo.eq

class FormRepository(private val collection: CoroutineCollection<FormEntity>) {

    suspend fun insert(form: FormEntity) : InsertOneResult{
        return  collection.insertOne(form)
    }

    suspend fun getFormsByUsers(userId: String): List<FormEntity> {
        return collection.find(FormEntity::userId eq userId).toList()
    }

}