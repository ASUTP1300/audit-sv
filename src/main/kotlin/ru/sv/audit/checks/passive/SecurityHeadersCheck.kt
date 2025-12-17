package ru.sv.audit.checks.passive

import org.springframework.stereotype.Component
import ru.sv.audit.checks.core.AuditCheck
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding
import java.net.HttpURLConnection
import java.net.URL

@Component
class SecurityHeadersCheck : AuditCheck {

    private val requiredHeaders = mapOf(
        "Strict-Transport-Security" to "HSTS header is missing. This header enforces HTTPS connections.",
        "X-Content-Type-Options" to "X-Content-Type-Options header is missing. It prevents MIME-sniffing attacks.",
        "X-Frame-Options" to "X-Frame-Options header is missing. It protects against clickjacking.",
        "Content-Security-Policy" to "Content-Security-Policy header is missing. It helps prevent XSS attacks."
    )

    override fun perform(context: AuditContext): List<Finding> {
        val findings = mutableListOf<Finding>()
        try {
            val url = URL(context.audit.normalizedUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "HEAD"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
            connection.connect()

            for ((header, description) in requiredHeaders) {
                if (connection.getHeaderField(header) == null) {
                    findings.add(
                        Finding(
                            code = "HEADER-MISSING-${header.uppercase()}",
                            title = "Missing Security Header: $header",
                            category = FindingCategory.CONTENT_SECURITY,
                            severity = Severity.MEDIUM,
                            description = description,
                            recommendation = "Configure the web server to send the $header header."
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // Connection errors are handled by other checks
        }
        return findings
    }
}
