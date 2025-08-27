package com.zain.api

import com.zain.api.controller.AppController
import com.zain.api.controller.AuthController
import com.zain.api.controller.UserController
import com.zain.api.repo.AppRepository
import com.zain.api.repo.AuthRepository
import com.zain.api.repo.UserRepository
import com.zain.api.routes.appRoutes
import com.zain.api.routes.authRoutes
import com.zain.api.routes.userRoutes
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(text = "500: $cause", status = HttpStatusCode.InternalServerError)
        }
    }
    val userRepository = UserRepository()
    val userController = UserController(userRepository)
    val appRepository = AppRepository()
    val appController = AppController(appRepository)

    val authepository = AuthRepository()
    val authController = AuthController(authepository)


    routing {
        get("/") {
            call.respondText("Hello World!")
        }
        trace { application.log.info("ROUTE: ${it.buildText()}") }

        userRoutes(userController)
        appRoutes(appController)
        authRoutes(authController)


    }
}
