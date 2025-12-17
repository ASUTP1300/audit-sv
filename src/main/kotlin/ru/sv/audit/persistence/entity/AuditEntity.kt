package ru.sv.audit.persistence.entity

import jakarta.persistence.*
import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.AuditStatus
import ru.sv.audit.domain.enums.RiskLevel
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "audits")
class AuditEntity(
    @Id
    val id: UUID,

    @Column(name = "created_at", nullable = false)
    val createdAt: OffsetDateTime,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: AuditStatus,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val mode: AuditMode,

    @Column(name = "target_url", nullable = false, columnDefinition = "TEXT")
    val targetUrl: String,

    @Column(name = "normalized_url", nullable = false, columnDefinition = "TEXT")
    val normalizedUrl: String,

    @Column(name = "final_url", columnDefinition = "TEXT")
    var finalUrl: String? = null,

    @Column(columnDefinition = "TEXT")
    var host: String? = null,

    @Column(name = "consent_active", nullable = false)
    val consentActive: Boolean,

    var score: Int? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level")
    var riskLevel: RiskLevel? = null,

    @Column(name = "error_code", columnDefinition = "TEXT")
    var errorCode: String? = null,

    @Column(name = "error_message", columnDefinition = "TEXT")
    var errorMessage: String? = null
)
