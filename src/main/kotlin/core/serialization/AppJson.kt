package com.wolfpilot.core.serialization

import kotlinx.serialization.json.Json

/**
 * JSON settings shared by HTTP (ContentNegotiation) and WebSocket messages,
 * so both follow the same rules.
 */
val AppJson = Json {
    ignoreUnknownKeys = true
}
