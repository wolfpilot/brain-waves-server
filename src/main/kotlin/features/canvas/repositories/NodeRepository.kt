package com.wolfpilot.features.canvas.repositories

import com.wolfpilot.core.db.Nodes
import com.wolfpilot.features.canvas.models.NodeDto
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import org.jetbrains.exposed.v1.jdbc.upsert
import java.time.OffsetDateTime
import kotlin.uuid.Uuid

class NodeRepository {
    suspend fun list(canvasId: Uuid): List<NodeDto> = suspendTransaction {
        Nodes.selectAll()
            .where { Nodes.canvasId eq canvasId }
            .orderBy(Nodes.zIndex)
            .map { it.toNodeDto() }
    }

    suspend fun upsert(
        canvasId: Uuid,
        node: NodeDto
    ) = suspendTransaction {
        Nodes.upsert(
            where = { Nodes.canvasId eq canvasId }
        ) {
            it[id] = node.id
            it[Nodes.canvasId] = canvasId
            it[type] = node.type
            it[zIndex] = node.zIndex
            it[x] = node.x
            it[y] = node.y
            it[width] = node.width
            it[height] = node.height
            it[updatedAt] = OffsetDateTime.now()
        }
    }

    suspend fun delete(
        canvasId: Uuid,
        nodeId: Uuid
    ) = suspendTransaction {
        Nodes.deleteWhere {
            (Nodes.id eq nodeId) and (Nodes.canvasId eq canvasId)
        } > 0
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