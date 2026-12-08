package com.example.minutekeeper.config

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component

/** API error 403: logged in, but your role is not allowed to do this -> JSON. */
@Component
class ApiAccessDeniedHandler : AccessDeniedHandler {

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        ApiJson.write(request, response, HttpStatus.FORBIDDEN, "You do not have permission to do this.")
    }
}
