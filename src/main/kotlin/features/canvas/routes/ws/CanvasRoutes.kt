package com.wolfpilot.features.canvas.routes.ws

import com.wolfpilot.features.canvas.models.ServerMessage
import com.wolfpilot.features.canvas.repositories.CanvasRepository
import io.ktor.server.routing.Route
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import kotlinx.serialization.json.Json
import kotlin.uuid.Uuid

private val json = Json { ignoreUnknownKeys = true }

private suspend fun WebSocketSession.sendMessage(message: ServerMessage) =
    send(Frame.Text(json.encodeToString<ServerMessage>(message)))

fun Route.canvasSocket(
    canvasRepository: CanvasRepository,
) {
    webSocket("/canvases/{canvasId}") {
        val canvasId = runCatching { Uuid.parse(call.parameters["canvasId"]!!) }.getOrNull()
        if (canvasId == null || !canvasRepository.checkExists(canvasId)) {
            close(CloseReason(4404, "Canvas not found"))

            return@webSocket
        }

        sendMessage(ServerMessage.Ack("YEZ"))
    }
}