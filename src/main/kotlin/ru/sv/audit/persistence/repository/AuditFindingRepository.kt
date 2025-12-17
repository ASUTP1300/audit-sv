package ru.sv.audit.persistence.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.sv.audit.persistence.entity.AuditFindingEntity
import java.util.UUID

interface AuditFindingRepository : JpaRepository<AuditFindingEntity, Long> {
    fun findAllByAuditId(auditId: UUID): List<AuditFindingEntity>
}
