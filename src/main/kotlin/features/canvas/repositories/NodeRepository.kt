package com.wolfpilot.features.canvas.repositories

import com.wolfpilot.core.db.Nodes
import com.wolfpilot.features.canvas.models.NodeDto
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import kotlin.uuid.Uuid

class NodeRepository {
    suspend fun list(canvasId: Uuid): List<NodeDto> = suspendTransaction {
        Nodes.selectAll()
            .where { Nodes.canvasId eq canvasId }
            .orderBy(Nodes.zIndex)
            .map { it.toNodeDto() }
    }
}

private fun ResultRow.toNodeDto() = NodeDto(
    id = this[Nodes.id],
    type = this[Nodes.type],
    zIndex = this[Nodes.zIndex],
    x = this[Nodes.x],
    y = this[Nodes.y],
    width = this[Nodes.width],
    height = this[Nodes.height],
)