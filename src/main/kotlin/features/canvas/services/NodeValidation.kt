package com.wolfpilot.features.canvas.services

import com.wolfpilot.features.canvas.models.NodeDto
import kotlin.math.abs

// Placeholder limits: match them to the client's grid size (canvasConfig.grid)
private const val MAX_NODE_SIZE = 10_000.0
private const val MAX_COORDINATE = 100_000.0

/**
 * Checks the rules the types alone can't guarantee.
 *
 * @throws InvalidNodeException with a message meant for the client.
 */
internal fun NodeDto.validate() {
    if (width <= 0 || height <= 0) {
        throw InvalidNodeException("Width and height must be positive")
    }

    if (width > MAX_NODE_SIZE || height > MAX_NODE_SIZE) {
        throw InvalidNodeException("Width and height must be at most $MAX_NODE_SIZE")
    }

    if (abs(x) > MAX_COORDINATE || abs(y) > MAX_COORDINATE) {
        throw InvalidNodeException("Position must be within ±$MAX_COORDINATE")
    }

    if (zIndex < 0) {
        throw InvalidNodeException("zIndex must not be negative")
    }
}
