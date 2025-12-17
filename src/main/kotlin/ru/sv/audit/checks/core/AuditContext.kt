package ru.sv.audit.checks.core

import ru.sv.audit.persistence.entity.AuditEntity

data class AuditContext(
    val audit: AuditEntity
    // We will add more to this context later, like HTTP clients
)
