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
class SensitivePathsCheck : AuditCheck {

    private val sensitivePaths = listOf(
        "/.env",
        "/.git/HEAD",
        "/docker-compose.yml",
        "/wp-config.php.bak",
        "/.ds_store"
    )

    override fun perform(context: AuditContext): List<Finding> {
        val findings = mutableListOf<Finding>()
        val baseUrl = context.audit.normalizedUrl.trimEnd('/')

        for (path in sensitivePaths) {
            try {
                val url = URL("$baseUrl$path")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "HEAD"
                connection.connectTimeout = 3000
                connection.readTimeout = 3000
                connection.connect()

                if (connection.responseCode == 200) {
                    findings.add(
                        Finding(
                            code = "SENSITIVE-PATH-FOUND",
                            title = "Sensitive File Exposed: $path",
                            category = FindingCategory.CONTENT_SECURITY,
                            severity = Severity.HIGH,
                            description = "The file $path is accessible publicly. This may expose sensitive information.",
                            recommendation = "Restrict access to $path or remove it from the public web root.",
                            evidence = mapOf("url" to url.toString())
                        )
                    )
                }
            } catch (e: Exception) {
                // Ignore connection errors for specific paths
            }
        }
        return findings
    }
}
