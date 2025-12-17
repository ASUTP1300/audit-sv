package ru.sv.audit.persistence.repository

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.test.context.ActiveProfiles
import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.AuditStatus
import ru.sv.audit.persistence.entity.AuditEntity
import ru.sv.audit.persistence.entity.AuditReportEntity
import java.time.OffsetDateTime
import java.util.UUID

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class AuditReportRepositoryTest {

    @Autowired
    private lateinit var entityManager: TestEntityManager

    @Autowired
    private lateinit var auditRepository: AuditRepository

    @Autowired
    private lateinit var auditReportRepository: AuditReportRepository

    @Test
    fun `should save and retrieve audit report`() {
        var audit = AuditEntity(
            id = UUID.randomUUID(),
            createdAt = OffsetDateTime.now(),
            updatedAt = OffsetDateTime.now(),
            status = AuditStatus.DONE,
            mode = AuditMode.PASSIVE,
            targetUrl = "https://example.com",
            normalizedUrl = "https://example.com",
            consentActive = false
        )
        audit = auditRepository.save(audit)
        
        entityManager.flush()
        entityManager.clear()

        val managedAudit = auditRepository.findById(audit.id).get()

        val report = AuditReportEntity(
            audit = managedAudit,
            summaryText = "Summary",
            reportMd = "# Report",
            reportHtml = "<h1>Report</h1>",
            generatedAt = OffsetDateTime.now()
        )
        auditReportRepository.save(report)

        entityManager.flush()
        entityManager.clear()

        val found = auditReportRepository.findById(audit.id)
        assertNotNull(found.get())
        assertEquals("Summary", found.get().summaryText)
        assertEquals(audit.id, found.get().auditId)
    }
}
