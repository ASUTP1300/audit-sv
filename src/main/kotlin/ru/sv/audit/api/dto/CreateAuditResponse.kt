package ru.sv.audit.api.dto

import ru.sv.audit.domain.enums.AuditStatus
import java.util.UUID

data class CreateAuditResponse(
    val auditId: UUID,
    val status: AuditStatus,
    val normalizedUrl: String
)
