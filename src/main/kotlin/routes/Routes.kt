package com.zain.api.routes


import com.zain.api.controller.AppController
import com.zain.api.controller.AuthController
import com.zain.api.controller.FormController
import com.zain.api.controller.PasswordResetController
import com.zain.api.model.AppModel
import com.zain.api.model.UserLoginReq
import com.zain.api.model.UserSignupReq
import com.zain.api.model.form.FormIn
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*


fun Route.passwordResetRoutes(controller: PasswordResetController) {

    post("/auth/forgot-password") {
        controller.handleForgotPassword(call)
    }

    post("/auth/reset-password") {
        controller.handleResetPassword(call)
    }
}


fun Route.authRoutes(controller: AuthController) {
    post("/signup") {
        val req = call.receive<UserSignupReq>()
        val result = controller.signUp(req)
        call.respond(HttpStatusCode.Created, result)

    }
    post("/login") {
        val req = call.receive<UserLoginReq>()
        val result = controller.login(req)
        call.respond(result)

    }
}


fun Route.formRoutes(controller: FormController) {
    post("/subscribe-topic") {
        val topic = call.request.queryParameters["topic"] ?: "general"
        val deviceToken = call.request.headers["deviceToken"] ?: ""

        val result = controller.subscribeDeviceToTopic(deviceToken, topic)
        call.respond(result)
    }
        post("/submit-form") {
            // Receive the form data
            val form = call.receive<FormIn>()

            // For testing, pass userId in header or use a default
            val userID = call.request.headers["userId"] ?: "test_user@example.com"

            // Get device token from header
            val deviceToken = call.request.headers["deviceToken"] ?: ""

            // Insert form and send FCM
            val response = controller.insertForm(form, userID, deviceToken)
            call.respond(response)
        }

        get("/get-form") {
            val userId = call.request.headers["userId"] ?: "test_user@example.com"
            val forms = controller.getFormByUser(userId)
            call.respond(forms)

    }

    post("/send-topic-message") {
        val params = call.receive<Map<String, String>>()
        val topic = params["topic"] ?: return@post call.respond(HttpStatusCode.BadRequest, "Missing topic")
        val title = params["title"] ?: "Default Title"
        val body = params["body"] ?: "Default Body"

        val response = controller.sendMessageToTopic(topic, title, body)
        call.respond(response)
    }



    get("/get-form") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal!!.payload.getClaim("email").asString()
            val forms = controller.getFormByUser(userId)
            call.respond(forms)
        }

}


fun Route.appRoutes(controller: AppController) {

    authenticate {

        post("/app-submit") {
            val result = call.receive<AppModel>()
            val principal = call.principal<JWTPrincipal>()
            val userID = principal!!.payload.getClaim("email").asString()
            val response = controller.submitApp(result, userID)
            call.respond(response)
        }
        get("/get-apps") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal!!.payload.getClaim("email").asString()
            println("Fetched apps for user: $userId")

            val forms = controller.getAppsByUser(userId)
            println("Forms fetched: $forms")

            call.respond(forms)
        }


        // Delete child app
        delete("/apps/{packageID}") {
            val packageID = call.parameters["packageID"] ?: return@delete call.respond(
                HttpStatusCode.BadRequest, "Package ID required"
            )
            val principal = call.principal<JWTPrincipal>()
            val userID = principal!!.payload.getClaim("email").asString()
            print(userID)
            println("Deleting packageID=$packageID for user=$userID")


            val deleted = controller.deleteAppByPackageID(packageID = packageID, userID = userID)
            call.respond(deleted)
//            else call.respond(HttpStatusCode.NotFound, "App not found")
        }

// Delete parent app
        delete("/apps/parent/{packageName}") {
            val packageName = call.parameters["packageName"] ?: return@delete call.respond(
                HttpStatusCode.BadRequest, "Package Name required"
            )
            val principal = call.principal<JWTPrincipal>()
            val userID = principal!!.payload.getClaim("email").asString()
            print(userID)

            val deleted = controller.deleteParentByPackageName(packageName = packageName, userID = userID)
            if (deleted) call.respond(HttpStatusCode.OK, "Parent package deleted successfully")
            else call.respond(HttpStatusCode.NotFound, "Parent package not found")
        }


        // gets app by package ID
        get("/app/by/{packageName}") {
            val packageID = call.parameters["packageName"] ?: return@get call.respond(
                HttpStatusCode.BadRequest, "Package Name is required"
            )

            val response = controller.getAppsByPackageID(packageID) // assuming userID not needed here
            call.respond(HttpStatusCode.OK, response)
        }



    }


}


//fun Route.userRoutes(controller: UserController) {
//    route("/users")
//    {
//        get {
//            call.respond(controller.getAllUsers())
//        }

//        get("{id}") {
//            val id = call.parameters["id"]?.toIntOrNull()
//            if (id == null) call.respond(HttpStatusCode.BadRequest)
//            else call.respond(controller.getUserId(id) as Any) ?: HttpStatusCode.NotFound
//        }
// post
//        post {
//            val user = call.receive<User>()
//            try {
//                UserValidator.validate(user)
//                val savedUser = controller.addUser(user)
//                call.respond(
//                    HttpStatusCode.OK, ApiResponse(
//                        success = true,
//                        message = "User Created Successfully",
//                        data = savedUser
//                    )
//                )
//            } catch (e: ValidationException) {
//                call.respond(
//                    HttpStatusCode.BadRequest, ApiResponse(
//                        success = false,
//                        message = e.message ?: "Validation failed",
//                        data = null
//                    )
//                )
//
//            }
//        }
//
//
//        put("{id}") {
//            val id = call.parameters["id"]?.toIntOrNull()
//            if (id == null) {
//                call.respond(
//                    HttpStatusCode.BadRequest, ApiResponse(
//                        success = false,
//                        message = "Invalid ID",
//                        data = null
//                    )
//                )
//                return@put
//            }
//
//            val user = call.receive<User>()
//            val updatedUser = controller.updateUser(id, user)
//            if (updatedUser == null) {
//                call.respond(
//                    HttpStatusCode.NotFound, ApiResponse(
//                        success = false,
//                        message = "User with id $id not found",
//                        data = null
//                    )
//                )
//            } else {
//                call.respond(
//                    HttpStatusCode.OK, ApiResponse(
//                        success = true,
//                        message = "User Updated Successfully $id",
//                        data = updatedUser
//                    )
//                )
//            }
//        }

//
//        delete("{id}") {
//            val id = call.parameters["id"]?.toIntOrNull()
//            if (id == null || !controller.deleteUser(id))
//                call.respond(HttpStatusCode.BadRequest)
//            else call.respond(HttpStatusCode.OK)
//        }
//    }
//}


//fun Route.appRoutes(controller: AppController) {
//
//    route("/zain-apps")
//    {
//        post {
//            val app = call.receive<AppModel>()
//            val savedApp = controller.submitApp(app)
//            call.respond(
//                HttpStatusCode.OK, ApiResponse(
//                    success = true,
//                    message = "Your App is Submitted",
//                    data = savedApp
//                )
//            )
//        }
//        get()
//        {
//            call.respond(controller.getApps())
//
//
//        }
//
//
//    }
//
//
//}