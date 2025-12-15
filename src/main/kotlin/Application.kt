package com.zain.api

import com.zain.api.database.Database
import io.github.cdimascio.dotenv.Dotenv
import io.github.cdimascio.dotenv.dotenv
import io.ktor.server.application.*
import kotlinx.coroutines.launch

import io.github.cdimascio.dotenv.dotenv

fun main(args: Array<String>) {
    // Load dotenv only for local development
    val dotenv = dotenv()

    // Read PORT from system env (App Engine) first, then fallback to .env, then 8080
    val port = System.getenv("PORT")?.toInt() ?: dotenv["PORT"]?.toInt() ?: 8080
    io.ktor.server.netty.EngineMain.main(args + arrayOf("-port=$port"))
}


suspend fun Application.module() {
    configureSerialization()
    configureHTTP()
    configureMonitoring()
    configureSecurity()
    configureRouting()
    launch {
        Database.ensureIndexes()
    }
}
