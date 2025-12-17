package ru.sv.audit.api.dto

import java.time.OffsetDateTime
import java.util.UUID

data class GetReportResponse(
    val auditId: UUID,
    val format: String,
    val content: String,
    val generatedAt: OffsetDateTime
)
