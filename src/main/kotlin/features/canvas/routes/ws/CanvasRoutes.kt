package com.wolfpilot.features.canvas.routes.ws

import com.wolfpilot.core.serialization.AppJson
import com.wolfpilot.features.canvas.models.ClientMessage
import com.wolfpilot.features.canvas.models.ServerMessage
import com.wolfpilot.features.canvas.repositories.CanvasRepository
import com.wolfpilot.features.canvas.repositories.NodeRepository
import io.ktor.server.application.log
import io.ktor.server.routing.Route
import io.ktor.server.websocket.WebSocketServerSession
import io.ktor.server.websocket.application
import io.ktor.server.websocket.sendSerialized
import io.ktor.server.websocket.webSocket
import io.ktor.utils.io.CancellationException
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.serialization.SerializationException
import kotlin.uuid.Uuid

/**
 * Always serialise as the sealed `ServerMessage` type, so the `"type"` field is included.
 * Sending a subtype directly (e.g. `Ack`) would leave it out.
 */
private suspend fun WebSocketServerSession.send(message: ServerMessage) =
    sendSerialized<ServerMessage>(message)

fun Route.canvasSocket(
    canvasRepository: CanvasRepository,
    nodeRepository: NodeRepository,
) {
    webSocket("/canvases/{canvasId}") {
        val canvasIdParam = call.parameters["canvasId"]

        val canvasId = try {
            Uuid.parse(canvasIdParam!!)
        } catch (_: Exception) {
            close(CloseReason(4400, "Invalid canvas ID: [$canvasIdParam]"))
            return@webSocket
        }

        if (!canvasRepository.checkExists(canvasId)) {
            close(CloseReason(4404, "Canvas not found"))
            return@webSocket
        }

        // Send initial state
        send(ServerMessage.Snapshot(nodeRepository.list(canvasId)))

        for (frame in incoming) {
            if (frame !is Frame.Text) continue

            val message = try {
                AppJson.decodeFromString<ClientMessage>(frame.readText())
            } catch (e: SerializationException) {
                send(ServerMessage.Error(null, "Invalid message"))
                continue
            }

            try {
                when (message) {
                    is ClientMessage.UpsertNode -> {
                        nodeRepository.upsert(canvasId, message.node)
                        send(ServerMessage.Ack(message.requestId))
                    }
                    is ClientMessage.DeleteNode -> {
                        nodeRepository.delete(canvasId, message.id)
                        send(ServerMessage.Ack(message.requestId))
                    }
                }
            } catch (e: IllegalArgumentException) {
                val errMessage = e.message ?: "Invalid node"

                send(ServerMessage.Error(message.requestId, errMessage))
            } catch (e: CancellationException) {
                // Throw again, don't treat coroutine cancellation as an error.
                throw e
            } catch (e: Exception) {
                application.log.error("Failed to handle ${message::class.simpleName}", e)
                send(ServerMessage.Error(message.requestId, "Internal server error"))
            }
        }
    }
}