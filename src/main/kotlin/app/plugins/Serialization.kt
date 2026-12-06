package com.wolfpilot.app.plugins

import com.wolfpilot.core.serialization.AppJson
import io.ktor.server.application.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation

fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(AppJson)
    }
}
