package com.example.minutekeeper.config

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint
import org.springframework.stereotype.Component

/**
 * ERROR 401 = "you are not logged in".
 *  - Normal page request  -> redirect to the login page.
 *  - AJAX (fetch) request -> answer 401 + JSON (JavaScript then sends you to the login page).
 */
@Component
class CustomAuthenticationEntryPoint : AuthenticationEntryPoint {

    private val loginRedirect = LoginUrlAuthenticationEntryPoint("/login")

    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {
        if (request.getHeader("X-Requested-With") == "XMLHttpRequest") {
            response.status = HttpStatus.UNAUTHORIZED.value()
            response.contentType = "application/json"
            response.characterEncoding = "UTF-8"
            response.writer.write("""{"status":401,"message":"Please log in first."}""")
        } else {
            loginRedirect.commence(request, response, authException)
        }
    }
}
