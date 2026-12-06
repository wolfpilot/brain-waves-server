package com.wolfpilot.app

import com.wolfpilot.app.plugins.WebSocketValidateOrigin
import com.wolfpilot.app.plugins.allowedOrigins
import com.wolfpilot.features.canvas.repositories.CanvasRepository
import com.wolfpilot.features.canvas.repositories.NodeRepository
import com.wolfpilot.features.canvas.routes.ws.canvasSocket
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.*
import io.ktor.websocket.*

fun Application.configureRouting() {
    val allowedOrigins = allowedOrigins()

    val canvasRepository = CanvasRepository()
    val nodeRepository = NodeRepository()

    routing {
        get("/health") {
            call.respond(HttpStatusCode.OK)
        }

        route("/ws") {
            install(WebSocketValidateOrigin) {
                this.allowedOrigins = allowedOrigins
            }

            webSocket("/health") {
                outgoing.send(Frame.Text("OK"))
            }

            canvasSocket(canvasRepository, nodeRepository, allowedOrigins)
        }
    }
}