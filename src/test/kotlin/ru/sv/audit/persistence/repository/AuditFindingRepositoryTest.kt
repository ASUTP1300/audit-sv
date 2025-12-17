package ru.sv.audit.persistence.repository

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.test.context.ActiveProfiles
import ru.sv.audit.domain.enums.*
import ru.sv.audit.persistence.entity.AuditEntity
import ru.sv.audit.persistence.entity.AuditFindingEntity
import java.time.OffsetDateTime
import java.util.UUID

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class AuditFindingRepositoryTest {

    @Autowired
    private lateinit var entityManager: TestEntityManager

    @Autowired
    private lateinit var auditRepository: AuditRepository

    @Autowired
    private lateinit var auditFindingRepository: AuditFindingRepository

    @Test
    fun `should save and retrieve audit finding`() {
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

        val finding = AuditFindingEntity(
            audit = managedAudit,
            code = "TEST-001",
            title = "Test Finding",
            category = FindingCategory.NETWORK,
            severity = Severity.HIGH,
            description = "Description",
            recommendation = "Recommendation",
            evidenceJson = "{}"
        )
        auditFindingRepository.save(finding)

        entityManager.flush()
        entityManager.clear()

        val found = auditFindingRepository.findById(finding.id!!)
        assertNotNull(found.get())
        assertEquals("TEST-001", found.get().code)
        assertEquals(audit.id, found.get().audit.id)
    }
}
