package com.zain.api

import com.zain.api.database.Database
import io.ktor.server.application.*
import kotlinx.coroutines.launch

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureSerialization()
    configureHTTP()
    configureMonitoring()
    configureSecurity()
    configureRouting()
    launch {
        Database.ensureIndexes()
    }
}
