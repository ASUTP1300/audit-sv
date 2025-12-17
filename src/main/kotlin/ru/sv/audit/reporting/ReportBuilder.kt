package ru.sv.audit.reporting

import com.vladsch.flexmark.html.HtmlRenderer
import com.vladsch.flexmark.parser.Parser
import org.springframework.stereotype.Component
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.persistence.entity.AuditEntity
import ru.sv.audit.persistence.entity.AuditReportEntity
import java.time.OffsetDateTime

@Component
class ReportBuilder {

    private val parser = Parser.builder().build()
    private val renderer = HtmlRenderer.builder().build()

    fun buildReport(audit: AuditEntity, findings: List<Finding>): AuditReportEntity {
        val markdown = buildMarkdown(audit, findings)
        val document = parser.parse(markdown)
        val html = renderer.render(document)
        val summary = "Audit for ${audit.targetUrl} completed with score ${audit.score} and risk level ${audit.riskLevel}."

        return AuditReportEntity(
            audit = audit,
            summaryText = summary,
            reportMd = markdown,
            reportHtml = html,
            generatedAt = OffsetDateTime.now()
        )
    }

    private fun buildMarkdown(audit: AuditEntity, findings: List<Finding>): String {
        val sb = StringBuilder()
        sb.append("# Security Audit Report\n\n")
        sb.append("**Target URL:** ${audit.targetUrl}\n")
        sb.append("**Date:** ${OffsetDateTime.now()}\n")
        sb.append("**Score:** ${audit.score}/100\n")
        sb.append("**Risk Level:** ${audit.riskLevel}\n\n")

        sb.append("## Executive Summary\n")
        if (findings.isEmpty()) {
            sb.append("No security issues were found during this audit.\n\n")
        } else {
            sb.append("A total of ${findings.size} findings were identified.\n\n")
        }

        if (findings.isNotEmpty()) {
            sb.append("## Findings\n\n")
            for (finding in findings) {
                sb.append("### [${finding.severity}] ${finding.title} (${finding.code})\n")
                sb.append("**Category:** ${finding.category}\n\n")
                sb.append("**Description:**\n${finding.description}\n\n")
                sb.append("**Recommendation:**\n${finding.recommendation}\n\n")
                if (finding.evidence.isNotEmpty()) {
                    sb.append("**Evidence:**\n```json\n${finding.evidence}\n```\n\n")
                }
                sb.append("---\n\n")
            }
        }

        return sb.toString()
    }
}
