package com.zain.api.routes

import com.zain.api.controller.AppController
import com.zain.api.controller.AuthController
import com.zain.api.controller.UserController
import com.zain.api.model.*
import com.zain.api.model.validations.UserValidator
import com.zain.api.model.validations.ValidationException
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*


fun Route.authRoutes(controller: AuthController) {

    post("/signup") {
        val user = call.receive<UserAuth>()

        if (user.name.isBlank() || user.email.isBlank() || user.password.isBlank()) {
            call.respond(
                HttpStatusCode.BadRequest,
                ApiResponse(success = false, message = "Name ,Email, Password is required", data = user)
            )
            return@post
        }

        if (controller.findByEmail(user.email) != null) {
            call.respond(
                HttpStatusCode.Conflict, ApiResponse(success = false, message = "Email Already Exist", data = null)
            )
        }

        val createdUser = controller.signUp(user)


        call.respond(
            HttpStatusCode.Created,
            AuthResponse(
                true,
                user = createdUser,
                token = ""

            )
        )
    }


    post("/login") {
        val credentials = call.receive<Map<String, String>>()
        val email = credentials["email"]?.trim()
        val password = credentials["password"]?.trim()

        if (email.isNullOrEmpty() || password.isNullOrEmpty()) {
            return@post call.respond(HttpStatusCode.BadRequest, "Email and Password cant be Empty !")

        }

        val token = controller.login(email, password)

        if (token != null) {
            call.respond(mapOf("token" to token))
        } else {
            call.respond(HttpStatusCode.Unauthorized, "Invalid Email or Password")
        }
    }

}


fun Route.userRoutes(controller: UserController) {
    route("/users")
    {
        get {
            call.respond(controller.getAllUsers())
        }

        get("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) call.respond(HttpStatusCode.BadRequest)
            else call.respond(controller.getUserId(id) as Any) ?: HttpStatusCode.NotFound
        }
        // post
        post {
            val user = call.receive<User>()
            try {
                UserValidator.validate(user)
                val savedUser = controller.addUser(user)
                call.respond(
                    HttpStatusCode.OK, ApiResponse(
                        success = true,
                        message = "User Created Successfully",
                        data = savedUser
                    )
                )
            } catch (e: ValidationException) {
                call.respond(
                    HttpStatusCode.BadRequest, ApiResponse(
                        success = false,
                        message = e.message ?: "Validation failed",
                        data = null
                    )
                )

            }
        }


        put("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(
                    HttpStatusCode.BadRequest, ApiResponse(
                        success = false,
                        message = "Invalid ID",
                        data = null
                    )
                )
                return@put
            }

            val user = call.receive<User>()
            val updatedUser = controller.updateUser(id, user)
            if (updatedUser == null) {
                call.respond(
                    HttpStatusCode.NotFound, ApiResponse(
                        success = false,
                        message = "User with id $id not found",
                        data = null
                    )
                )
            } else {
                call.respond(
                    HttpStatusCode.OK, ApiResponse(
                        success = true,
                        message = "User Updated Successfully $id",
                        data = updatedUser
                    )
                )
            }
        }


        delete("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null || !controller.deleteUser(id))
                call.respond(HttpStatusCode.BadRequest)
            else call.respond(HttpStatusCode.OK)
        }
    }
}


fun Route.appRoutes(controller: AppController) {

    route("/zain-apps")
    {
        post {
            val app = call.receive<AppModel>()
            val savedApp = controller.submitApp(app)
            call.respond(
                HttpStatusCode.OK, ApiResponse(
                    success = true,
                    message = "Your App is Submitted",
                    data = savedApp
                )
            )
        }
        get()
        {
            call.respond(controller.getApps())


        }


    }


}