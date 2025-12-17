package ru.sv.report

import org.junit.jupiter.api.Test
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.RiskLevel
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.persistence.entity.AuditEntity
import ru.sv.audit.reporting.ReportBuilder
import java.io.File
import java.time.OffsetDateTime
import java.util.UUID

class ReportGeneratorTest {

    @Test
    fun generateSampleReport() {
        val reportBuilder = ReportBuilder()

        val audit = AuditEntity(
            id = UUID.randomUUID(),
            createdAt = OffsetDateTime.now(),
            updatedAt = OffsetDateTime.now(),
            status = ru.sv.audit.domain.enums.AuditStatus.DONE,
            mode = ru.sv.audit.domain.enums.AuditMode.ACTIVE,
            targetUrl = "https://example.com",
            normalizedUrl = "https://example.com",
            host = "example.com",
            consentActive = true,
            score = 50,
            riskLevel = RiskLevel.MEDIUM
        )

        val findings = listOf(
            Finding(
                code = "HEADER-MISSING-X-FRAME-OPTIONS",
                title = "Missing Security Header: X-Frame-Options",
                category = FindingCategory.CONTENT_SECURITY,
                severity = Severity.MEDIUM,
                description = "X-Frame-Options header is missing. It protects against clickjacking.",
                recommendation = "Configure the web server to send the X-Frame-Options header."
            ),
            Finding(
                code = "DNS-SPF-MISSING",
                title = "SPF Record Missing",
                category = FindingCategory.DNS,
                severity = Severity.MEDIUM,
                description = "No SPF record found for the domain. This makes it easier for attackers to spoof emails.",
                recommendation = "Add a TXT record for SPF to your DNS settings."
            )
        )

        val reportEntity = reportBuilder.buildReport(audit, findings)

        val reportDir = File("build/reports/audit")
        if (!reportDir.exists()) {
            reportDir.mkdirs()
        }
        File("build/reports/audit/sample-report.html").writeText(reportEntity.reportHtml)
    }
}
