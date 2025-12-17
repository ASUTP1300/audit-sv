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
class HttpToHttpsRedirectCheck : AuditCheck {
    override fun perform(context: AuditContext): List<Finding> {
        val targetUrl = context.audit.normalizedUrl
        val httpUrl = if (targetUrl.startsWith("https://")) {
            targetUrl.replace("https://", "http://")
        } else {
            targetUrl
        }

        try {
            val url = URL(httpUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = false
            connection.requestMethod = "HEAD"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.connect()

            val responseCode = connection.responseCode
            val locationHeader = connection.getHeaderField("Location")

            if (responseCode in 300..399 && locationHeader != null && locationHeader.startsWith("https://")) {
                return emptyList() // Redirects to HTTPS, all good
            }

            return listOf(
                Finding(
                    code = "HTTP-REDIRECT-001",
                    title = "HTTP to HTTPS Redirect Missing",
                    description = "The server does not automatically redirect HTTP traffic to HTTPS. Response code: $responseCode, Location: $locationHeader",
                    recommendation = "Configure the web server to redirect all HTTP traffic to HTTPS with a 301 or 302 status code.",
                    category = FindingCategory.ENCRYPTION,
                    severity = Severity.HIGH
                )
            )

        } catch (e: Exception) {
            return listOf(
                Finding(
                    code = "HTTP-REDIRECT-002",
                    title = "HTTP Connection Failed",
                    description = "Could not connect to the server over HTTP to check for redirection: ${e.message}",
                    recommendation = "Ensure port 80 is open and the server is listening.",
                    category = FindingCategory.NETWORK,
                    severity = Severity.MEDIUM
                )
            )
        }
    }
}
