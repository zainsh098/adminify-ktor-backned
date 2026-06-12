package com.zain.api.database

import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import com.zain.api.model.AppListResponseEntity
import com.zain.api.model.DeviceEntity
import com.zain.api.model.UserEntity
import com.zain.api.model.form.FormEntity
import com.zain.api.model.password.PasswordResetToken
import io.github.cdimascio.dotenv.dotenv
import org.litote.kmongo.coroutine.CoroutineClient
import org.litote.kmongo.coroutine.CoroutineDatabase
import org.litote.kmongo.coroutine.coroutine
import org.litote.kmongo.reactivestreams.KMongo

object Database {
    private val dotenv = dotenv()

    private val mongoUser: String = dotenv["MONGO_USER"] ?: error("MONGO_USER missing in .env")
    private val mongoPass: String = dotenv["MONGO_PASS"] ?: error("MONGO_PASS missing in .env")
    private val mongoDb: String = dotenv["MONGO_DB"] ?: "demoApp"

    // build connection string
    private val connectionUri =
        "mongodb+srv://$mongoUser:$mongoPass@cluster0.2kw2m.mongodb.net/?retryWrites=true&w=majority"

    // Create a CoroutineClient
    val client: CoroutineClient = KMongo.createClient(connectionUri).coroutine

    val db: CoroutineDatabase = client.getDatabase(mongoDb)

    val users = db.getCollection<UserEntity>()
    val forms = db.getCollection<FormEntity>()
    val apps = db.getCollection<AppListResponseEntity>()
    val resetTokens = db.getCollection<PasswordResetToken>()
    val devices = db.getCollection<DeviceEntity>()

    // call once at startup
    suspend fun ensureIndexes() {
        users.createIndex(
            Indexes.ascending("email"),
            IndexOptions().unique(true)
        )
        devices.createIndex(
            Indexes.ascending("deviceId"),
            IndexOptions().unique(true)
        )
    }
}
