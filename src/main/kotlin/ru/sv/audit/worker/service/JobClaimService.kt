package ru.sv.audit.worker.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.sv.audit.persistence.repository.AuditRepository
import java.time.OffsetDateTime
import java.util.UUID

@Service
class JobClaimService(
    private val auditRepository: AuditRepository
) {
    private val logger = LoggerFactory.getLogger(JobClaimService::class.java)

    @Transactional
    fun claimNextAuditId(): UUID? {
        val audit = auditRepository.selectNextQueuedAudit() ?: return null
        val id = audit.id
        
        val updated = auditRepository.markRunning(id, OffsetDateTime.now())
        return if (updated == 1) {
            logger.info("Claimed audit job: {}", id)
            id
        } else {
            logger.warn("Failed to mark audit job as RUNNING: {}", id)
            null
        }
    }
}
