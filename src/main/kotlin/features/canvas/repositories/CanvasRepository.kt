package com.wolfpilot.features.canvas.repositories

import com.wolfpilot.core.db.Canvases
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import kotlin.uuid.Uuid

class CanvasRepository {
    suspend fun checkExists(canvasId: Uuid): Boolean = suspendTransaction {
        Canvases.selectAll().where { Canvases.id eq canvasId }.any()
    }
}