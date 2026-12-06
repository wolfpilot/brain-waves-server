package com.wolfpilot.features.canvas.services

import com.wolfpilot.features.canvas.models.NodeDto
import com.wolfpilot.features.canvas.repositories.CanvasRepository
import com.wolfpilot.features.canvas.repositories.NodeRepository
import kotlin.uuid.Uuid

class CanvasService(
    private val canvasRepository: CanvasRepository,
    private val nodeRepository: NodeRepository,
) {
    /**
     * Returns all nodes of an existing canvas.
     *
     * @throws CanvasNotFoundException if the canvas doesn't exist.
     */
    suspend fun loadNodes(canvasId: Uuid): List<NodeDto> {
        if (!canvasRepository.checkExists(canvasId)) {
            throw CanvasNotFoundException(canvasId)
        }

        return nodeRepository.list(canvasId)
    }

    suspend fun saveNode(canvasId: Uuid, node: NodeDto) {
        nodeRepository.upsert(canvasId, node)
    }

    /**
     * Deleting a node that doesn't exist (anymore) isn't an error,
     * so retrying a delete is safe.
     */
    suspend fun deleteNode(canvasId: Uuid, nodeId: Uuid) {
        nodeRepository.delete(canvasId, nodeId)
    }
}
