package ru.sv.audit.domain.model

import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity

data class Finding(
    val code: String,
    val title: String,
    val category: FindingCategory,
    val severity: Severity,
    val description: String,
    val recommendation: String,
    val evidence: Map<String, Any> = emptyMap()
)
