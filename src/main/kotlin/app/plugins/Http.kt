package com.wolfpilot.app.plugins

import io.ktor.server.application.*
import io.ktor.http.*
import io.ktor.server.plugins.cors.routing.*

/**
 * Origins allowed to call the API and open WebSocket connections.
 *
 * Read from `app.allowedOrigins`, a comma-separated list such as
 * "http://localhost:5173,https://example.com". Missing or empty allows none.
 */
fun Application.allowedOrigins(): Set<String> {
    val value = environment.config.propertyOrNull("app.allowedOrigins")?.getString().orEmpty()

    return if (value.isEmpty()) {
        emptySet()
    } else {
        value.split(",")
            .map { it.trim().trimEnd('/') }
            .filter { it.isNotEmpty() }
            .toSet()
    }
}

fun Application.configureHttp() {
    val allowedOrigins = allowedOrigins()

    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowOrigins { origin -> origin in allowedOrigins }
    }
}
