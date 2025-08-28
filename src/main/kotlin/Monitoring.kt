package com.zain.api

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.slf4j.event.*

fun Application.configureMonitoring() {
    install(CallLogging) {
        level = Level.INFO
        // level = Level.WARN // log warnings and errors
        // level = Level.INFO // log general info (default)
        level = Level.DEBUG // detailed logs (dev use)
         level = Level.TRACE // most detailed
        filter { call -> call.request.path().startsWith("/") }
    }
}
