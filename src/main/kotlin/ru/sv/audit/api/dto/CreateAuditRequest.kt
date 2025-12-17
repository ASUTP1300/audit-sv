package ru.sv.audit.api.dto

import jakarta.validation.constraints.NotBlank
import ru.sv.audit.domain.enums.AuditMode

data class CreateAuditRequest(
    @field:NotBlank
    val url: String,
    val mode: AuditMode?,
    val consentActive: Boolean?
)
