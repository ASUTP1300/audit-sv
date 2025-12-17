package ru.sv.audit.persistence.repository

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.test.context.ActiveProfiles
import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.AuditStatus
import ru.sv.audit.persistence.entity.AuditEntity
import java.time.OffsetDateTime
import java.util.UUID

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class AuditRepositoryTest {

    @Autowired
    private lateinit var entityManager: TestEntityManager

    @Autowired
    private lateinit var auditRepository: AuditRepository

    @Test
    fun `should save and retrieve audit`() {
        val audit = AuditEntity(
            id = UUID.randomUUID(),
            createdAt = OffsetDateTime.now(),
            updatedAt = OffsetDateTime.now(),
            status = AuditStatus.QUEUED,
            mode = AuditMode.PASSIVE,
            targetUrl = "https://example.com",
            normalizedUrl = "https://example.com",
            consentActive = false
        )
        auditRepository.save(audit)

        val found = auditRepository.findById(audit.id)
        assertNotNull(found.get())
        assertEquals(audit.id, found.get().id)
    }

    @Test
    fun `should correctly claim next queued audit`() {
        val auditId = UUID.randomUUID()
        var audit = AuditEntity(
            id = auditId,
            createdAt = OffsetDateTime.now(),
            updatedAt = OffsetDateTime.now(),
            status = AuditStatus.QUEUED,
            mode = AuditMode.PASSIVE,
            targetUrl = "https://example.com",
            normalizedUrl = "https://example.com",
            consentActive = false
        )
        audit = entityManager.persistAndFlush(audit)

        val queuedAudit = auditRepository.selectNextQueuedAudit()
        assertNotNull(queuedAudit)
        assertEquals(auditId, queuedAudit!!.id)

        val updatedCount = auditRepository.markRunning(queuedAudit.id, OffsetDateTime.now())
        assertEquals(1, updatedCount)

        entityManager.flush()
        entityManager.clear()

        val updatedAudit = auditRepository.findById(auditId).get()
        assertEquals(AuditStatus.RUNNING, updatedAudit.status)

        val nextQueuedAudit = auditRepository.selectNextQueuedAudit()
        assertNull(nextQueuedAudit)
    }
}
