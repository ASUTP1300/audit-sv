package ru.sv.audit.api.dto

import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.AuditStatus
import ru.sv.audit.domain.enums.RiskLevel
import java.time.OffsetDateTime
import java.util.UUID

data class GetAuditResponse(
    val id: UUID,
    val createdAt: OffsetDateTime,
    val updatedAt: OffsetDateTime,
    val status: AuditStatus,
    val mode: AuditMode,
    val targetUrl: String,
    val normalizedUrl: String,
    val finalUrl: String?,
    val host: String?,
    val consentActive: Boolean,
    val score: Int?,
    val riskLevel: RiskLevel?,
    val errorCode: String?,
    val errorMessage: String?,
    val findings: List<FindingShortDto>
)
