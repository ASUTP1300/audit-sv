package ru.sv.audit.persistence.entity

import jakarta.persistence.*
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity

@Entity
@Table(name = "audit_findings")
class AuditFindingEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audit_id", nullable = false)
    val audit: AuditEntity,

    @Column(nullable = false, columnDefinition = "TEXT")
    val code: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    val title: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val category: FindingCategory,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val severity: Severity,

    @Column(nullable = false, columnDefinition = "TEXT")
    val description: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    val recommendation: String,

    @Column(name = "evidence_json", nullable = false, columnDefinition = "TEXT")
    val evidenceJson: String
)
