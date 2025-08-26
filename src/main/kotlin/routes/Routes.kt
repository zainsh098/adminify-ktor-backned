package com.zain.api.routes

import com.zain.api.controller.AppController
import com.zain.api.controller.UserController
import com.zain.api.model.ApiResponse
import com.zain.api.model.AppModel
import com.zain.api.model.User
import com.zain.api.model.validations.UserValidator
import com.zain.api.model.validations.ValidationException
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*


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