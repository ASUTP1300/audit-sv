package ru.sv.audit.worker.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AuditJobService(
    private val jobClaimService: JobClaimService,
    private val auditExecutionService: AuditExecutionService
) {
    private val logger = LoggerFactory.getLogger(AuditJobService::class.java)

    fun tickOnce() {
        val auditId = jobClaimService.claimNextAuditId() ?: return
        
        try {
            auditExecutionService.executeAudit(auditId)
        } catch (e: Exception) {
            // The error is already logged and handled by AuditExecutionService
            // We just catch it here to prevent the scheduler from stopping
            logger.error("Audit job {} failed at the top level: {}", auditId, e.message)
        }
    }
}
