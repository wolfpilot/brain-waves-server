package com.wolfpilot.features.canvas.services

import kotlin.uuid.Uuid

/**
 * Problems the canvas service reports to its callers.
 *
 * Each route decides what they mean for its client, e.g. closing a WebSocket
 * or sending an error message.
 */
sealed class CanvasException(message: String) : Exception(message)

class CanvasNotFoundException(canvasId: Uuid) : CanvasException("Canvas not found: $canvasId")

class InvalidNodeException(message: String) : CanvasException(message)

class NoCanvasLoadedException : CanvasException("No canvas loaded")
