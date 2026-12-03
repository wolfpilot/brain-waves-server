package com.wolfpilot

import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.*

class ServerTest {
    @Test
    fun health() = testApplication {
        configure()

        assertEquals(HttpStatusCode.OK, client.get("/health").status)
    }
}
