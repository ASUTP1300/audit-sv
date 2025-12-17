package ru.sv.audit.persistence.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import ru.sv.audit.persistence.entity.AuditEntity
import java.time.OffsetDateTime
import java.util.UUID

interface AuditRepository : JpaRepository<AuditEntity, UUID> {

    @Query(
        value = """
            SELECT * 
            FROM audits 
            WHERE status = 'QUEUED' 
            ORDER BY created_at ASC 
            LIMIT 1 
            FOR UPDATE SKIP LOCKED
        """,
        nativeQuery = true
    )
    fun selectNextQueuedAudit(): AuditEntity?

    @Modifying
    @Query("UPDATE AuditEntity a SET a.status = 'RUNNING', a.updatedAt = :updatedAt WHERE a.id = :id AND a.status = 'QUEUED'")
    fun markRunning(id: UUID, updatedAt: OffsetDateTime): Int
}
