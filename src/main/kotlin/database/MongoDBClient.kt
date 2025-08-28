package com.zain.api.database

import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import com.zain.api.model.UserEntity
import org.litote.kmongo.coroutine.CoroutineClient
import org.litote.kmongo.coroutine.CoroutineDatabase
import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.reactivestreams.KMongo

object Database {
    private val mongoUser: String = System.getenv("zainshak009") ?: error("MONGO_USER missing")
    private val mongoPass: String = System.getenv("zainsh098") ?: error("MONGO_PASS missing")
    private val mongoDb: String = System.getenv("MONGO_DB") ?: "demoApp"


    // Create a CoroutineClient
    val client: CoroutineClient =
        KMongo.createClient(
            "mongodb+srv://$mongoUser:$mongoPass@cluster0.2kw2m.mongodb.net/?retryWrites=true&w=majority"
        ).coroutine


    val db: CoroutineDatabase = client.getDatabase(mongoDb)

    val users = db.getCollection<UserEntity>()

    // call once at startup
    suspend fun ensureIndexes() {
        users.createIndex(
            Indexes.ascending("email"),
            IndexOptions().unique(true)
        )
    }
}
//    val appCollection: CoroutineCollection<AppModel> = appDb.getCollection()

// Collection
//    val userCollection: CoroutineCollection<User> = db.getCollection()
//    val authUserCollection: CoroutineCollection<UserAuth> = db.getCollection()

