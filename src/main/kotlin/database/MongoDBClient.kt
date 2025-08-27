package com.zain.api.database

import com.zain.api.model.AppListResponse
import com.zain.api.model.AppModel
import com.zain.api.model.User
import com.zain.api.model.UserAuth
import org.litote.kmongo.coroutine.CoroutineClient
import org.litote.kmongo.coroutine.CoroutineCollection
import org.litote.kmongo.coroutine.CoroutineDatabase
import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.reactivestreams.KMongo

object Database {

    const val password = "zainsh098"

    // Create a CoroutineClient
    val client: CoroutineClient =
        KMongo.createClient(
            "mongodb+srv://zainshak009:$password@cluster0.2kw2m.mongodb.net"
        ).coroutine

    // Database
    val db: CoroutineDatabase = client.getDatabase("demoApp")

    val appDb: CoroutineDatabase = client.getDatabase("appDB")


    val appCollection: CoroutineCollection<AppModel> = appDb.getCollection()

    // Collection
    val userCollection: CoroutineCollection<User> = db.getCollection()
    val authUserCollection: CoroutineCollection<UserAuth> = db.getCollection()
}
