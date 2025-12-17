package ru.sv.audit.checks.passive

import org.springframework.stereotype.Component
import ru.sv.audit.checks.core.AuditCheck
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding
import java.net.URL
import java.security.cert.CertificateExpiredException
import java.security.cert.CertificateNotYetValidException
import java.security.cert.X509Certificate
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLHandshakeException

@Component
class TlsCertificateValidityCheck : AuditCheck {

    override fun perform(context: AuditContext): List<Finding> {
        val targetUrl = context.audit.normalizedUrl
        if (!targetUrl.startsWith("https://")) {
            return emptyList()
        }

        try {
            val url = URL(targetUrl)
            val connection = url.openConnection() as HttpsURLConnection
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.requestMethod = "HEAD"
            
            try {
                connection.connect()
            } catch (e: SSLHandshakeException) {
                 return listOf(
                    Finding(
                        code = "TLS-ERROR",
                        title = "SSL Handshake Failed",
                        category = FindingCategory.ENCRYPTION,
                        severity = Severity.CRITICAL,
                        description = "Failed to establish SSL connection: ${e.message}. This often indicates an invalid or untrusted certificate.",
                        recommendation = "Check the server's SSL certificate configuration."
                    )
                )
            }

            val certificates = connection.serverCertificates
            if (certificates.isEmpty()) {
                 return listOf(
                    Finding(
                        code = "TLS-MISSING",
                        title = "No Certificates",
                        category = FindingCategory.ENCRYPTION,
                        severity = Severity.CRITICAL,
                        description = "The server did not present any certificates.",
                        recommendation = "Configure SSL certificates on the server."
                    )
                )
            }

            val serverCert = certificates[0] as X509Certificate
            val findings = mutableListOf<Finding>()

            try {
                serverCert.checkValidity()
            } catch (e: CertificateExpiredException) {
                findings.add(createFinding("TLS-EXPIRED", "Certificate Expired", "The certificate expired on ${serverCert.notAfter}.", Severity.CRITICAL))
            } catch (e: CertificateNotYetValidException) {
                findings.add(createFinding("TLS-NOT-YET-VALID", "Certificate Not Yet Valid", "The certificate is not valid until ${serverCert.notBefore}.", Severity.CRITICAL))
            }

            val daysUntilExpiration = ChronoUnit.DAYS.between(Instant.now(), serverCert.notAfter.toInstant())
            if (daysUntilExpiration in 0..30) {
                findings.add(createFinding("TLS-EXPIRING-SOON", "Certificate Expiring Soon", "The certificate will expire in $daysUntilExpiration days.", Severity.MEDIUM))
            }

            return findings

        } catch (e: Exception) {
            return listOf(
                Finding(
                    code = "TLS-CONN-ERROR",
                    title = "TLS Check Failed",
                    category = FindingCategory.ENCRYPTION,
                    severity = Severity.HIGH,
                    description = "An error occurred while checking TLS: ${e.message}",
                    recommendation = "Ensure the server is accessible."
                )
            )
        }
    }

    private fun createFinding(code: String, title: String, description: String, severity: Severity): Finding {
        return Finding(
            code = code,
            title = title,
            category = FindingCategory.ENCRYPTION,
            severity = severity,
            description = description,
            recommendation = "Renew or replace the SSL certificate."
        )
    }
}
