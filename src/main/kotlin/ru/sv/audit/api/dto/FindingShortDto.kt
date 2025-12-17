package ru.sv.audit.api.dto

import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity

data class FindingShortDto(
    val code: String,
    val title: String,
    val category: FindingCategory,
    val severity: Severity
)
