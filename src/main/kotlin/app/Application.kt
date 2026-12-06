package com.wolfpilot.app

import com.wolfpilot.app.plugins.configureHttp
import com.wolfpilot.app.plugins.configureSerialization
import com.wolfpilot.app.plugins.configureStatusPages
import com.wolfpilot.app.plugins.configureWebsockets
import com.wolfpilot.core.db.configureDatabase
import io.ktor.server.application.Application

fun Application.module() {
    configureHttp()
    configureSerialization()
    configureStatusPages()
    configureDatabase()
    configureWebsockets()
    configureRouting()
}