package ru.sv.audit.persistence.entity

import jakarta.persistence.*
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "audit_reports")
class AuditReportEntity(
    @Id
    @Column(name = "audit_id")
    val auditId: UUID? = null,

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "audit_id")
    val audit: AuditEntity,

    @Column(name = "summary_text", nullable = false, columnDefinition = "TEXT")
    var summaryText: String,

    @Column(name = "report_md", nullable = false, columnDefinition = "TEXT")
    var reportMd: String,

    @Column(name = "report_html", nullable = false, columnDefinition = "TEXT")
    var reportHtml: String,

    @Column(name = "generated_at", nullable = false)
    var generatedAt: OffsetDateTime
)
