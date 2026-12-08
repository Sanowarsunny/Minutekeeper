package com.example.minutekeeper.controller.api

import com.example.minutekeeper.dto.ApiError
import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

/**
 * ONE place that turns every exception of the API controllers into the same JSON error:
 * {"timestamp":..., "status":404, "error":"Not Found", "message":"...", "path":"/api/meetings/99"}
 */
@RestControllerAdvice(basePackages = ["com.example.minutekeeper.controller.api"])
class ApiExceptionHandler {

    private val log = LoggerFactory.getLogger(ApiExceptionHandler::class.java)

    private fun build(status: HttpStatus, message: String, request: HttpServletRequest,
                      fieldErrors: Map<String, String>? = null): ResponseEntity<ApiError> =
        ResponseEntity.status(status).body(
            ApiError(status = status.value(), error = status.reasonPhrase, message = message,
                path = request.requestURI, fieldErrors = fieldErrors)
        )

    // 400: the JSON body breaks a validation rule (empty title, wrong date ...)
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validation(e: MethodArgumentNotValidException, request: HttpServletRequest): ResponseEntity<ApiError> {
        val fields = e.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "invalid value") }
        return build(HttpStatus.BAD_REQUEST, "Validation failed", request, fields)
    }

    // 400: the body is not valid JSON, or has a wrong value (example: "status":"FINISHED")
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun unreadable(e: HttpMessageNotReadableException, request: HttpServletRequest) =
        build(HttpStatus.BAD_REQUEST, "The JSON body is missing, broken or has a wrong value.", request)

    // 400: /api/meetings/abc  (id is not a number)
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun wrongType(e: MethodArgumentTypeMismatchException, request: HttpServletRequest) =
        build(HttpStatus.BAD_REQUEST, "Parameter '${e.name}' has a wrong type.", request)

    // 403: thrown by our own checks (example: editing somebody else's meeting)
    @ExceptionHandler(AccessDeniedException::class)
    fun denied(e: AccessDeniedException, request: HttpServletRequest) =
        build(HttpStatus.FORBIDDEN, e.message ?: "You do not have permission to do this.", request)

    // everything else
    @ExceptionHandler(Exception::class)
    fun other(e: Exception, request: HttpServletRequest): ResponseEntity<ApiError> {
        // Spring's own exceptions (404 from ResponseStatusException, 415, 405 ...) already know their status
        if (e is ErrorResponse) {
            val status = HttpStatus.valueOf(e.statusCode.value())
            return build(status, e.body.detail ?: status.reasonPhrase, request)
        }
        log.error("Unexpected error in API", e)
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error.", request)
    }
}
