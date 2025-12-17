package ru.sv.audit.checks.core

import org.springframework.stereotype.Component
import ru.sv.audit.checks.active.LimitedLoadCheck
import ru.sv.audit.checks.active.PortScanCheck
import ru.sv.audit.checks.active.SqlInjectionHeuristicCheck
import ru.sv.audit.checks.active.XssReflectionHeuristicCheck
import ru.sv.audit.domain.enums.AuditMode

@Component
class CheckRegistry(
    allChecks: List<AuditCheck>
) {
    private val passiveChecks: List<AuditCheck>
    private val activeChecks: List<AuditCheck>

    init {
        // A better approach would be to use annotations on the check classes
        activeChecks = allChecks.filter { 
            it is PortScanCheck || 
            it is SqlInjectionHeuristicCheck || 
            it is XssReflectionHeuristicCheck || 
            it is LimitedLoadCheck 
        }
        passiveChecks = allChecks - activeChecks.toSet()
    }

    fun getChecksForMode(mode: AuditMode, consentActive: Boolean): List<AuditCheck> {
        return when (mode) {
            AuditMode.PASSIVE -> passiveChecks
            AuditMode.ACTIVE -> if (consentActive) {
                passiveChecks + activeChecks
            } else {
                passiveChecks
            }
        }
    }
}
