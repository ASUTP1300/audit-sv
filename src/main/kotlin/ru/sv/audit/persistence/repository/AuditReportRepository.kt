package ru.sv.audit.persistence.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.sv.audit.persistence.entity.AuditReportEntity
import java.util.UUID

interface AuditReportRepository : JpaRepository<AuditReportEntity, UUID>
