package com.wolfpilot.features.canvas.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
enum class NodeType {
    @SerialName("rectangle") RECTANGLE,
    @SerialName("circle") CIRCLE,
}

@Serializable
data class NodeDto(
    val id: Uuid,
    val type: NodeType,
    val zIndex: Int,
    val x: Double,
    val y: Double,
    val width: Double,
    val height: Double,
)

@Serializable
sealed interface ClientMessage {
    val requestId: String

    @Serializable @SerialName("canvas.load")
    data class LoadCanvas(
        override val requestId: String,
        val canvasId: Uuid
    ) : ClientMessage

    @Serializable @SerialName("node.upsert")
    data class UpsertNode(
        override val requestId: String,
        val node: NodeDto
    ) : ClientMessage

    @Serializable @SerialName("node.delete")
    data class DeleteNode(
        override val requestId: String,
        val nodeId: Uuid
    ) : ClientMessage
}

@Serializable
sealed interface ServerMessage {
    @Serializable @SerialName("canvas.snapshot")
    data class Snapshot(
        val requestId: String,
        val nodes: List<NodeDto>
    ) : ServerMessage

    @Serializable @SerialName("ack")
    data class Ack(
        val requestId: String
    ) : ServerMessage

    @Serializable @SerialName("error")
    data class Error(
        val requestId: String?,
        val message: String
    ) : ServerMessage
}