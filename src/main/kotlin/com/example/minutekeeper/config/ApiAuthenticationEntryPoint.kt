package com.example.minutekeeper.config

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component

/** API error 401: no login data or wrong username/password -> JSON (never a login page). */
@Component
class ApiAuthenticationEntryPoint : AuthenticationEntryPoint {

    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {
        // this header makes a browser open its small username/password pop-up
        response.setHeader("WWW-Authenticate", "Basic realm=\"MinuteKeeper API\"")
        ApiJson.write(request, response, HttpStatus.UNAUTHORIZED, "Authentication required: wrong or missing username/password.")
    }
}
