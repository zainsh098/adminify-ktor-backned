package com.zain.api.database

import com.zain.api.model.User
import org.litote.kmongo.coroutine.CoroutineClient
import org.litote.kmongo.coroutine.CoroutineDatabase
import org.litote.kmongo.coroutine.CoroutineCollection
import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.reactivestreams.KMongo

object Database {

    // Create a CoroutineClient
    val client: CoroutineClient = KMongo.createClient().coroutine

    // Database
    val db: CoroutineDatabase = client.getDatabase("demoApp")

    // Collection
    val userCollection: CoroutineCollection<User> = db.getCollection()
}
