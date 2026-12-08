package com.example.minutekeeper.config

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import java.time.Instant

/** Writes the standard JSON error answer (used by the API security handlers). */
object ApiJson {

    private fun escape(s: String) =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", "")

    fun write(request: HttpServletRequest, response: HttpServletResponse, status: HttpStatus, message: String) {
        response.status = status.value()
        response.contentType = "application/json"
        response.characterEncoding = "UTF-8"
        response.writer.write(
            """{"timestamp":"${Instant.now()}","status":${status.value()},"error":"${escape(status.reasonPhrase)}","message":"${escape(message)}","path":"${escape(request.requestURI)}"}"""
        )
    }
}
