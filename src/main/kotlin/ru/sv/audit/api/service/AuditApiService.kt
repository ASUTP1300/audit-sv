package ru.sv.audit.api.service

import org.springframework.context.annotation.Lazy
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import ru.sv.audit.api.dto.*
import ru.sv.audit.api.error.ActiveConsentRequiredException
import ru.sv.audit.api.error.AuditNotFoundException
import ru.sv.audit.api.error.ReportNotReadyException
import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.AuditStatus
import ru.sv.audit.persistence.entity.AuditEntity
import ru.sv.audit.persistence.repository.AuditFindingRepository
import ru.sv.audit.persistence.repository.AuditRepository
import ru.sv.audit.persistence.repository.AuditReportRepository
import ru.sv.audit.util.url.UrlNormalizer
import ru.sv.audit.worker.service.AuditExecutionService
import java.time.OffsetDateTime
import java.util.*

@Service
class AuditApiService(
    private val auditRepository: AuditRepository,
    private val auditFindingRepository: AuditFindingRepository,
    private val auditReportRepository: AuditReportRepository,
    private val urlNormalizer: UrlNormalizer,
    @Lazy private val auditExecutionService: AuditExecutionService
) {

    fun createAudit(request: CreateAuditRequest): CreateAuditResponse {
        val mode = request.mode ?: AuditMode.PASSIVE
        val consentActive = request.consentActive ?: false

        if (mode == AuditMode.ACTIVE && !consentActive) {
            throw ActiveConsentRequiredException()
        }

        val (normalizedUrl, host) = urlNormalizer.normalize(request.url)

        val audit = AuditEntity(
            id = UUID.randomUUID(),
            createdAt = OffsetDateTime.now(),
            updatedAt = OffsetDateTime.now(),
            status = AuditStatus.QUEUED,
            mode = mode,
            targetUrl = request.url,
            normalizedUrl = normalizedUrl,
            host = host,
            consentActive = consentActive
        )
        auditRepository.save(audit)

        return CreateAuditResponse(
            auditId = audit.id,
            status = audit.status,
            normalizedUrl = audit.normalizedUrl
        )
    }

    fun createAndRunSyncAuditReport(request: CreateAuditRequest): ResponseEntity<ByteArray> {
        val createResponse = createAudit(request)
        val auditId = createResponse.auditId

        auditExecutionService.executeAudit(auditId)
        val reportBytes = auditExecutionService.getAuditReportDocx(auditId)

        val headers = HttpHeaders()
        headers.contentType = MediaType.valueOf("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        headers.setContentDispositionFormData("attachment", "report-$auditId.docx")

        return ResponseEntity(reportBytes, headers, HttpStatus.OK)
    }

    fun getAudit(id: UUID): GetAuditResponse {
        val audit = auditRepository.findById(id).orElseThrow { AuditNotFoundException(id) }
        
        // In a real app, you'd probably want to paginate this
        val findings = auditFindingRepository.findAllByAuditId(id).map {
            FindingShortDto(
                code = it.code,
                title = it.title,
                category = it.category,
                severity = it.severity
            )
        }

        return GetAuditResponse(
            id = audit.id,
            createdAt = audit.createdAt,
            updatedAt = audit.updatedAt,
            status = audit.status,
            mode = audit.mode,
            targetUrl = audit.targetUrl,
            normalizedUrl = audit.normalizedUrl,
            finalUrl = audit.finalUrl,
            host = audit.host,
            consentActive = audit.consentActive,
            score = audit.score,
            riskLevel = audit.riskLevel,
            errorCode = audit.errorCode,
            errorMessage = audit.errorMessage,
            findings = findings
        )
    }

    fun getReport(id: UUID, format: String): GetReportResponse {
        val audit = auditRepository.findById(id).orElseThrow { AuditNotFoundException(id) }
        if (audit.status != AuditStatus.DONE) {
            throw ReportNotReadyException(id)
        }

        val report = auditReportRepository.findById(id).orElseThrow { ReportNotReadyException(id) }

        val content = when (format.uppercase()) {
            "HTML" -> report.reportHtml
            "MARKDOWN" -> report.reportMd
            else -> report.reportHtml // Default to HTML
        }

        return GetReportResponse(
            auditId = id,
            format = format.uppercase(),
            content = content,
            generatedAt = report.generatedAt
        )
    }
}
