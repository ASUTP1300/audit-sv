package ru.sv.audit.api.error

data class ApiErrorResponse(
    val code: String,
    val message: String,
    val traceId: String
)
