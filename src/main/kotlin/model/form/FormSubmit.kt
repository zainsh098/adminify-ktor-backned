package com.zain.api.model.form

import kotlinx.serialization.Serializable
import org.bson.codecs.pojo.annotations.BsonId
import org.bson.types.ObjectId


@Serializable
data class FormIn(
    val title: String,
    val description: String
)

@Serializable
data class FormEntity(
    @BsonId val id: String = ObjectId().toHexString(),
    val userId: String,
    val title: String,
    val description: String
)