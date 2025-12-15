package com.zain.api

import com.zain.api.controller.*
import com.zain.api.database.Database
import com.zain.api.notification.NotificationHelper.getAccessToken
import com.zain.api.notification.NotificationHelper.initializeFirebaseAdmin
import com.zain.api.repo.AppRepository
import com.zain.api.repo.AuthRepository
import com.zain.api.repo.FormRepository
import com.zain.api.repo.UserRepository
import com.zain.api.routes.appRoutes
import com.zain.api.routes.authRoutes
import com.zain.api.routes.formRoutes
import com.zain.api.routes.passwordResetRoutes
import com.zain.api.service.PasswordResetService
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

suspend fun Application.configureRouting() {

    // ✅ Initialize Firebase Admin FIRST
    val fcmServiceAccountPath = "src/main/resources/adminify-firebase-service-account.json"
    initializeFirebaseAdmin(fcmServiceAccountPath)
    val fcmProjectId = "fusion-notification-936b5" // Your Firebase project ID
    val fcmAccessToken = getAccessToken(fcmServiceAccountPath)
    val userRepository = UserRepository()
    val userController = UserController(userRepository)

    val authepository = AuthRepository()
    val authController = AuthController(authepository)

    val formRepository = FormRepository(Database.forms)


    val formController = FormController(
        repository = formRepository,
        fcmProjectId = fcmProjectId,
        fcmAccessToken = fcmAccessToken
    )

    val appRepository = AppRepository(Database.apps)
    val appController = AppController(appRepository)

    val passwordService = PasswordResetService
    val passwordResetController = PasswordResetController(passwordService)

    routing {
        get("/") {
            call.respondText("Hello World!")
        }
        trace { application.log.info("ROUTE: ${it.buildText()}") }

        authRoutes(authController)
        formRoutes(formController)
        appRoutes(appController)
        passwordResetRoutes(passwordResetController)
    }
}

