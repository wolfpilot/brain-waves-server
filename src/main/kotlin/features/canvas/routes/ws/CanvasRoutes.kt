package com.wolfpilot.features.canvas.routes.ws

import com.wolfpilot.features.canvas.models.ServerMessage
import com.wolfpilot.features.canvas.repositories.CanvasRepository
import io.ktor.server.routing.Route
import io.ktor.server.websocket.WebSocketServerSession
import io.ktor.server.websocket.sendSerialized
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.close
import kotlin.uuid.Uuid

/**
 * Always serialise as the sealed `ServerMessage` type, so the `"type"` field is included.
 * Sending a subtype directly (e.g. `Ack`) would leave it out.
 */
private suspend fun WebSocketServerSession.send(message: ServerMessage) =
    sendSerialized<ServerMessage>(message)

fun Route.canvasSocket(
    canvasRepository: CanvasRepository,
) {
    webSocket("/canvases/{canvasId}") {
        val canvasId = runCatching { Uuid.parse(call.parameters["canvasId"]!!) }.getOrNull()
        if (canvasId == null || !canvasRepository.checkExists(canvasId)) {
            close(CloseReason(4404, "Canvas not found"))

            return@webSocket
        }

        send(ServerMessage.Ack("YEZ"))
    }
}