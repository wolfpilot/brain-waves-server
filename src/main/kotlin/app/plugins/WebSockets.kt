package com.wolfpilot.app.plugins

import com.wolfpilot.core.serialization.AppJson
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.server.application.*
import io.ktor.server.websocket.*
import kotlin.time.Duration.Companion.seconds

fun Application.configureWebsockets() {
    install(WebSockets) {
        pingPeriod = 15.seconds
        timeout = 15.seconds
        maxFrameSize = 1_048_576 // 1 MB, so a single huge message can't exhaust memory
        masking = false
        contentConverter = KotlinxWebsocketSerializationConverter(AppJson)
    }
}
