package ru.sv.audit.checks.core

import ru.sv.audit.domain.model.Finding

interface AuditCheck {
    fun perform(context: AuditContext): List<Finding>
}
