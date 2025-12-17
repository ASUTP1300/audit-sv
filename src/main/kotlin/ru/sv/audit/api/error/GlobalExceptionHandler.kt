package ru.sv.audit.api.error

import org.slf4j.MDC
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private fun buildErrorResponse(status: HttpStatus, message: String): ResponseEntity<ApiErrorResponse> {
        val traceId = MDC.get(TraceIdFilter.TRACE_ID_MDC_KEY) ?: "unknown"
        val errorResponse = ApiErrorResponse(
            code = status.name,
            message = message,
            traceId = traceId
        )
        return ResponseEntity(errorResponse, status)
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(ex: MethodArgumentNotValidException): ResponseEntity<ApiErrorResponse> {
        val errors = ex.bindingResult.fieldErrors
            .map { it.defaultMessage }
            .joinToString(", ")
        return buildErrorResponse(HttpStatus.BAD_REQUEST, errors)
    }

    @ExceptionHandler(InvalidUrlException::class)
    fun handleInvalidUrl(ex: InvalidUrlException): ResponseEntity<ApiErrorResponse> {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid URL provided")
    }

    @ExceptionHandler(ActiveConsentRequiredException::class)
    fun handleActiveConsentRequired(ex: ActiveConsentRequiredException): ResponseEntity<ApiErrorResponse> {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.message ?: "Active consent is required")
    }

    @ExceptionHandler(AuditNotFoundException::class)
    fun handleAuditNotFound(ex: AuditNotFoundException): ResponseEntity<ApiErrorResponse> {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.message ?: "Audit not found")
    }

    @ExceptionHandler(ReportNotReadyException::class)
    fun handleReportNotReady(ex: ReportNotReadyException): ResponseEntity<ApiErrorResponse> {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.message ?: "Report is not ready")
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ApiErrorResponse> {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred")
    }
}
