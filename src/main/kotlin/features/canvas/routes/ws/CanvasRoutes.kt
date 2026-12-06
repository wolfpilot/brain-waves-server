package com.wolfpilot.features.canvas.routes.ws

import com.wolfpilot.core.serialization.AppJson
import com.wolfpilot.features.canvas.models.ClientMessage
import com.wolfpilot.features.canvas.models.ServerMessage
import com.wolfpilot.features.canvas.services.CanvasException
import com.wolfpilot.features.canvas.services.CanvasNotFoundException
import com.wolfpilot.features.canvas.services.CanvasService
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

fun Route.canvasSocket(canvasService: CanvasService) {
    webSocket("/canvases/{canvasId}") {
        val canvasIdParam = call.parameters["canvasId"]

        val canvasId = try {
            Uuid.parse(canvasIdParam!!)
        } catch (_: Exception) {
            close(CloseReason(4400, "Invalid canvas ID: [$canvasIdParam]"))
            return@webSocket
        }

        val nodes = try {
            canvasService.loadNodes(canvasId)
        } catch (_: CanvasNotFoundException) {
            close(CloseReason(4404, "Canvas not found"))
            return@webSocket
        }

        // Send initial state
        send(ServerMessage.Snapshot(nodes))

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
                        canvasService.saveNode(canvasId, message.node)
                        send(ServerMessage.Ack(message.requestId))
                    }
                    is ClientMessage.DeleteNode -> {
                        canvasService.deleteNode(canvasId, message.id)
                        send(ServerMessage.Ack(message.requestId))
                    }
                }
            } catch (e: CanvasException) {
                // Expected problems, e.g. an invalid node: tell the client which request failed
                send(ServerMessage.Error(message.requestId, e.message ?: "Request failed"))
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