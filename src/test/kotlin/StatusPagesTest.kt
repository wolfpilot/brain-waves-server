package com.wolfpilot

import com.wolfpilot.app.plugins.ErrorResponse
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.testing.testApplication
import kotlin.test.*

class StatusPagesTest {
    private fun statusPagesTest(block: suspend io.ktor.server.testing.ApplicationTestBuilder.() -> Unit) =
        testApplication {
            configure()

            routing {
                get("/test/bad-request") { throw BadRequestException("Width must be positive") }
                get("/test/not-found") { throw NotFoundException("Node not found") }
                get("/test/crash") { error("Secret internal details") }
                post("/test/json") { call.respond(call.receive<ErrorResponse>()) }
            }

            block()
        }

    @Test
    fun `bad request returns 400 with its message`() = statusPagesTest {
        val response = client.get("/test/bad-request")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        assertEquals("""{"error":"Width must be positive"}""", response.bodyAsText())
    }

    @Test
    fun `not found returns 404 with its message`() = statusPagesTest {
        val response = client.get("/test/not-found")

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals("""{"error":"Node not found"}""", response.bodyAsText())
    }

    @Test
    fun `unexpected error returns 500 without leaking details`() = statusPagesTest {
        val response = client.get("/test/crash")

        assertEquals(HttpStatusCode.InternalServerError, response.status)
        assertEquals("""{"error":"Internal server error"}""", response.bodyAsText())
    }

    @Test
    fun `body without a JSON content type returns 415`() = statusPagesTest {
        val response = client.post("/test/json") {
            contentType(ContentType.Text.Plain)
            setBody("""{"error":"hello"}""")
        }

        assertEquals(HttpStatusCode.UnsupportedMediaType, response.status)
        assertEquals("""{"error":"Unsupported media type"}""", response.bodyAsText())
    }

    @Test
    fun `malformed JSON returns 400`() = statusPagesTest {
        val response = client.post("/test/json") {
            contentType(ContentType.Application.Json)
            setBody("""{"error":""")
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
    }
}
