package ru.sv.audit.checks.passive

import org.springframework.stereotype.Component
import ru.sv.audit.checks.core.AuditCheck
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity
import java.net.HttpURLConnection
import java.net.URL

@Component
class HttpsAvailabilityCheck : AuditCheck {
    override fun perform(context: AuditContext): List<Finding> {
        val url = URL(context.audit.normalizedUrl)
        if (url.protocol != "https") {
            return listOf(
                Finding(
                    code = "HTTPS-001",
                    title = "HTTPS Not Used",
                    description = "The normalized URL does not use HTTPS. This is a prerequisite for many security checks.",
                    recommendation = "Ensure the URL is configured to use HTTPS.",
                    category = FindingCategory.ENCRYPTION,
                    severity = Severity.CRITICAL
                )
            )
        }

        try {
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "HEAD"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.connect()

            if (connection.responseCode !in 200..399) {
                return listOf(
                    Finding(
                        code = "HTTPS-002",
                        title = "HTTPS Not Available",
                        description = "Could not connect to the server over HTTPS. The server returned response code: ${connection.responseCode}.",
                        recommendation = "Ensure the server is running and accessible over HTTPS.",
                        category = FindingCategory.NETWORK,
                        severity = Severity.HIGH
                    )
                )
            }
        } catch (e: Exception) {
            return listOf(
                Finding(
                    code = "HTTPS-003",
                    title = "HTTPS Connection Failed",
                    description = "An error occurred while trying to connect over HTTPS: ${e.message}",
                    recommendation = "Check DNS and firewall settings. Ensure the server is running correctly.",
                    category = FindingCategory.NETWORK,
                    severity = Severity.HIGH
                )
            )
        }

        return emptyList()
    }
}
