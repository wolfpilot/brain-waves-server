package com.wolfpilot.app

import com.wolfpilot.app.plugins.allowedOrigins
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*

fun Application.configureRouting() {
    val allowedOrigins = allowedOrigins()

    routing {
        get("/health") {
            call.respond(HttpStatusCode.OK)
        }

        webSocket("/ws") {
            /**
             * CORS doesn't apply to WebSockets, so check the origin ourselves.
             *
             * Browsers always send it, while other clients (curl, tests) must set it.
             */
            val origin = call.request.headers[HttpHeaders.Origin]

            if (origin == null || origin !in allowedOrigins) {
                close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "Origin not allowed"))

                return@webSocket
            }

            for (frame in incoming) {
                if (frame is Frame.Text) {
                    val text = frame.readText()

                    outgoing.send(Frame.Text("YOU SAID: $text"))

                    if (text.equals("bye", ignoreCase = true)) {
                        close(CloseReason(CloseReason.Codes.NORMAL, "Client said BYE"))
                    }
                }
            }
        }
    }
}