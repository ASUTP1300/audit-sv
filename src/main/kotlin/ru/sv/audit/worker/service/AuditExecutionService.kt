package ru.sv.audit.worker.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.checks.core.CheckRunner
import ru.sv.audit.domain.enums.AuditStatus
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.domain.scoring.ScoringService
import ru.sv.audit.persistence.entity.AuditEntity
import ru.sv.audit.persistence.entity.AuditFindingEntity
import ru.sv.audit.persistence.repository.AuditFindingRepository
import ru.sv.audit.persistence.repository.AuditReportRepository
import ru.sv.audit.persistence.repository.AuditRepository
import ru.sv.audit.reporting.ReportBuilder
import ru.sv.report.service.GostReportGenerator
import java.time.OffsetDateTime
import java.util.UUID
import ru.sv.report.dto.AuditDto as ReportAuditDto
import ru.sv.report.dto.FindingDto as ReportFindingDto
import ru.sv.report.dto.RiskLevel as ReportRiskLevel
import ru.sv.report.dto.Severity as ReportSeverity

@Service
class AuditExecutionService(
    private val auditRepository: AuditRepository,
    private val auditFindingRepository: AuditFindingRepository,
    private val auditReportRepository: AuditReportRepository,
    private val checkRunner: CheckRunner,
    private val scoringService: ScoringService,
    private val reportBuilder: ReportBuilder,
    private val reportGenerator: GostReportGenerator
) {
    private val logger = LoggerFactory.getLogger(AuditExecutionService::class.java)
    private val objectMapper: ObjectMapper = jacksonObjectMapper()

    @Transactional
    fun executeAudit(auditId: UUID) {
        logger.info("Executing audit: {}", auditId)
        
        try {
            val audit = auditRepository.findById(auditId).orElseThrow { 
                IllegalStateException("Audit not found: $auditId") 
            }

            val context = AuditContext(audit)
            val findings = checkRunner.runChecks(context)
            persistFindings(audit, findings)

            val scoreResult = scoringService.calculate(findings)
            audit.score = scoreResult.score
            audit.riskLevel = scoreResult.riskLevel
            
            val newReportData = reportBuilder.buildReport(audit, findings)
            val report = auditReportRepository.findById(audit.id!!).orElse(null)

            if (report != null) {
                // Update existing report
                report.summaryText = newReportData.summaryText
                report.reportMd = newReportData.reportMd
                report.reportHtml = newReportData.reportHtml
                report.generatedAt = newReportData.generatedAt
                auditReportRepository.save(report)
            } else {
                // Save new report
                auditReportRepository.save(newReportData)
            }
            
            audit.status = AuditStatus.DONE
            audit.updatedAt = OffsetDateTime.now()
            
            auditRepository.save(audit)
            
            logger.info("Audit finished: {}", auditId)
        } catch (e: Exception) {
            logger.error("Audit failed: {}", auditId, e)
            handleFailure(auditId, e)
            throw e // Re-throw to ensure caller knows it failed
        }
    }

    @Transactional(readOnly = true)
    fun getAuditReportDocx(auditId: UUID): ByteArray {
        val audit = auditRepository.findById(auditId).orElseThrow {
            IllegalStateException("Audit not found: $auditId")
        }
        val findings = auditFindingRepository.findAllByAuditId(audit.id!!)

        val reportDto = toReportDto(audit, findings)
        return reportGenerator.generate(reportDto)
    }

    private fun toReportDto(audit: AuditEntity, findings: List<AuditFindingEntity>): ReportAuditDto {
        return ReportAuditDto(
            id = audit.id.toString(),
            createdAt = audit.createdAt.toString(),
            updatedAt = audit.updatedAt.toString(),
            status = audit.status.name,
            mode = audit.mode.name,
            targetUrl = audit.targetUrl,
            host = audit.host!!,
            score = audit.score ?: 0,
            riskLevel = audit.riskLevel?.let { ReportRiskLevel.valueOf(it.name) } ?: ReportRiskLevel.LOW,
            findings = findings.map {
                ReportFindingDto(
                    code = it.code,
                    title = it.title,
                    category = it.category.name,
                    severity = it.severity.let { sev -> ReportSeverity.valueOf(sev.name) }
                )
            }
        )
    }

    private fun persistFindings(audit: AuditEntity, findings: List<Finding>) {
        val entities = findings.map {
            AuditFindingEntity(
                audit = audit,
                code = it.code,
                title = it.title,
                category = it.category,
                severity = it.severity,
                description = it.description,
                recommendation = it.recommendation,
                evidenceJson = objectMapper.writeValueAsString(it.evidence)
            )
        }
        auditFindingRepository.saveAll(entities)
    }

    private fun handleFailure(auditId: UUID, e: Exception) {
        try {
            val audit = auditRepository.findById(auditId).orElse(null) ?: return
            audit.status = AuditStatus.FAILED
            audit.errorCode = e.javaClass.simpleName
            audit.errorMessage = e.message
            audit.updatedAt = OffsetDateTime.now()
            auditRepository.save(audit)
        } catch (ex: Exception) {
            logger.error("Failed to update audit status to FAILED: {}", auditId, ex)
        }
    }
}
