package com.example.minutekeeper.config

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.security.web.csrf.CsrfException
import org.springframework.stereotype.Component

/**
 * ERROR 403 = "you ARE logged in, but you are not allowed to do this".
 *  - Normal page request  -> shows templates/error/403.html
 *  - AJAX (fetch) request -> answers 403 + JSON message
 */
@Component
class CustomAccessDeniedHandler : AccessDeniedHandler {

    private val log = LoggerFactory.getLogger(CustomAccessDeniedHandler::class.java)

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        log.warn("Access denied for '{}' on {} {}", CurrentUser.name() ?: "anonymous", request.method, request.requestURI)

        // A CSRF problem usually means: the page was open too long (session or token expired)
        val message = if (accessDeniedException is CsrfException)
            "Your page is out of date. Please reload it and try again."
        else
            "You do not have permission to do this."

        if (request.getHeader("X-Requested-With") == "XMLHttpRequest") {
            response.status = HttpStatus.FORBIDDEN.value()
            response.contentType = "application/json"
            response.characterEncoding = "UTF-8"
            response.writer.write("""{"status":403,"message":"$message"}""")
        } else {
            // Tomcat forwards to /error -> Spring Boot renders templates/error/403.html
            response.sendError(HttpServletResponse.SC_FORBIDDEN, message)
        }
    }
}
