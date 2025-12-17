package ru.sv.report.service.impl

import org.apache.poi.xwpf.usermodel.XWPFDocument
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import ru.sv.report.dto.AuditDto
import ru.sv.report.dto.FindingDto
import ru.sv.report.dto.RiskLevel
import ru.sv.report.dto.Severity
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream

class GostReportGeneratorImplTest {

    @Test
    fun `generate report integration test`() {
        val generator = GostReportGeneratorImpl()

        val findings = listOf(
            FindingDto("DNS-DMARC-MISSING", "DMARC Record Missing", "DNS", Severity.MEDIUM),
            FindingDto("DNS-SPF-MISSING", "SPF Record Missing", "DNS", Severity.MEDIUM),
            FindingDto("HEADER-MISSING-STRICT-TRANSPORT-SECURITY", "Missing Security Header: Strict-Transport-Security", "CONTENT_SECURITY", Severity.MEDIUM),
            FindingDto("HEADER-MISSING-X-CONTENT-TYPE-OPTIONS", "Missing Security Header: X-Content-Type-Options", "CONTENT_SECURITY", Severity.MEDIUM),
            FindingDto("HEADER-MISSING-X-FRAME-OPTIONS", "Missing Security Header: X-Frame-Options", "CONTENT_SECURITY", Severity.MEDIUM),
            FindingDto("HEADER-MISSING-CONTENT-SECURITY-POLICY", "Missing Security Header: Content-Security-Policy", "CONTENT_SECURITY", Severity.MEDIUM),
            FindingDto("PORT-OPEN", "Common Port Open: 21", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 22", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 23", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 25", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 53", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 80", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 110", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 143", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 443", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 465", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 587", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 993", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 995", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 3306", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 5432", "NETWORK", Severity.INFO),
            FindingDto("PORT-OPEN", "Common Port Open: 8080", "NETWORK", Severity.INFO)
        )

        val auditDto = AuditDto(
            id = "be52eb19-f03e-47e9-a40b-34713bea3fd2",
            createdAt = "2025-12-14T02:15:57.3304311+03:00",
            updatedAt = "2025-12-14T02:16:03.8524514+03:00",
            status = "DONE",
            mode = "ACTIVE",
            targetUrl = "https://gameland.ru/",
            host = "gameland.ru",
            score = 40,
            riskLevel = RiskLevel.MEDIUM,
            findings = findings
        )

        val reportBytes = generator.generate(auditDto)

        // Save the file for manual inspection (optional, but useful)
        val outputFile = File("build/test-results/test/test_report.docx")
        outputFile.parentFile.mkdirs()
        FileOutputStream(outputFile).use { it.write(reportBytes) }
        println("Report generated at: ${outputFile.absolutePath}")

        // Verify content
        val doc = XWPFDocument(ByteArrayInputStream(reportBytes))
        // Extract text from paragraphs
        val paragraphText = doc.paragraphs.joinToString("\n") { it.text }
        
        // Extract text from tables
        val tableText = doc.tables.joinToString("\n") { table ->
            table.rows.joinToString("\n") { row ->
                row.tableCells.joinToString(" | ") { cell -> cell.text }
            }
        }
        
        val fullText = paragraphText + "\n" + tableText
        doc.close()

        assertTrue(fullText.contains("ОТЧЁТ"), "Report should contain title")
        assertTrue(fullText.contains("Сайт: https://gameland.ru/"), "Report should contain target URL")
        assertTrue(fullText.contains("DNS-DMARC-MISSING"), "Report should contain finding code")
        assertTrue(fullText.contains("Ограничить доступ к сетевым сервисам"), "Report should contain recommendations")
        assertTrue(fullText.contains("Настоящий отчёт носит аналитический характер"), "Report should contain disclaimer")
    }
}
