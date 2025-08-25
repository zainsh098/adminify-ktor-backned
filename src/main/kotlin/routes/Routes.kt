package com.zain.api.routes

import com.zain.api.controller.UserController
import com.zain.api.model.ApiResponse
import com.zain.api.model.User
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
            else call.respond(controller.getUserId(id)) ?: HttpStatusCode.NotFound

        }
        post {
            val user = call.receive<User>()
            val savedUser = controller.addUser(user)
            call.respond(
                HttpStatusCode.Created, ApiResponse(
                    success = true,
                    message = "User Created Successfully",
                    data = savedUser
                )
            )
        }
        put("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            val user = call.receive<User>()
            if (id == null || !controller.updateUser(id, user))
                call.respond(HttpStatusCode.BadRequest)
            else call.respond(HttpStatusCode.OK)
        }
        delete("{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null || !controller.deleteUser(id))
                call.respond(HttpStatusCode.BadRequest)
            else call.respond(HttpStatusCode.OK)
        }


    }


}