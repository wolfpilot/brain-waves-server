package com.wolfpilot.app.plugins

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.createRouteScopedPlugin
import io.ktor.server.response.respond

class WebSocketValidateOriginConfig {
    var allowedOrigins: Set<String> = emptySet()
}

/**
 * Rejects WebSocket handshakes except for whitelisted origins.
 *
 * CORS doesn't apply to WebSockets, so check the origin ourselves.
 * Browsers always send it, whereas other clients (Postman, curl, tests)
 * must set it manually.
 */
val WebSocketValidateOrigin = createRouteScopedPlugin(
    name = "WebSocketValidateOrigin",
    createConfiguration = ::WebSocketValidateOriginConfig,
) {
    val allowedOrigins = pluginConfig.allowedOrigins

    onCall { call ->
        val origin = call.request.headers[HttpHeaders.Origin]

        if (origin == null || origin !in allowedOrigins) {
            call.respond(HttpStatusCode.Forbidden)
        }
    }
}