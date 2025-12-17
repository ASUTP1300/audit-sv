package ru.sv.audit.checks.core

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import ru.sv.audit.domain.model.Finding

@Component
class CheckRunner(
    private val checkRegistry: CheckRegistry
) {
    private val logger = LoggerFactory.getLogger(CheckRunner::class.java)

    fun runChecks(context: AuditContext): List<Finding> {
        val findings = mutableListOf<Finding>()
        val checks = checkRegistry.getChecksForMode(context.audit.mode, context.audit.consentActive)

        for (check in checks) {
            try {
                findings.addAll(check.perform(context))
            } catch (e: Exception) {
                logger.warn("Check failed: ${check.javaClass.simpleName}", e)
                // Optionally, create a finding to represent the check failure
            }
        }
        return findings
    }
}
