package com.zain.api

import com.zain.api.controller.UserController
import com.zain.api.repo.UserRepository
import com.zain.api.routes.userRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureSerialization()
    configureHTTP()
    configureMonitoring()
    configureRouting()

}
