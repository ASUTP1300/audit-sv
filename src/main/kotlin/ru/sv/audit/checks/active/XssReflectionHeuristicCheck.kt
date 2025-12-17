package ru.sv.audit.checks.active

import org.springframework.stereotype.Component
import ru.sv.audit.checks.core.AuditCheck
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.util.config.ActiveLimitsProperties
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

@Component
class XssReflectionHeuristicCheck(private val limits: ActiveLimitsProperties) : AuditCheck {

    private val payload = "<script>alert('XSS')</script>"

    override fun perform(context: AuditContext): List<Finding> {
        if (context.audit.mode != AuditMode.ACTIVE || !context.audit.consentActive) {
            return emptyList()
        }

        val targetUrl = context.audit.normalizedUrl
        if (!targetUrl.contains("?")) {
            return emptyList()
        }

        val findings = mutableListOf<Finding>()
        val baseUrl = targetUrl.substringBefore("?")
        val queryParams = targetUrl.substringAfter("?").split("&")
        val paramsToTest = queryParams.take(limits.maxParams)

        for (param in paramsToTest) {
            val (key, _) = if (param.contains("=")) param.split("=", limit = 2) else listOf(param, "")

            try {
                // Simple injection
                val testUrlString = "$baseUrl?$key=$payload"
                val url = URL(testUrlString)

                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 3000
                connection.readTimeout = 3000
                
                val responseCode = connection.responseCode
                if (responseCode == 200) {
                    val content = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
                    
                    if (content.contains(payload)) {
                        findings.add(
                            Finding(
                                code = "XSS-REFLECTED",
                                title = "Reflected XSS Vulnerability",
                                category = FindingCategory.VULNERABILITY,
                                severity = Severity.HIGH,
                                description = "The application reflects user input without proper sanitization in parameter '$key'.",
                                recommendation = "Ensure all user input is properly encoded before being rendered in the browser.",
                                evidence = mapOf("payload" to payload, "url" to testUrlString)
                            )
                        )
                    }
                }
                
                Thread.sleep((1000 / limits.maxRps).toLong())

            } catch (e: Exception) {
                // Ignore
            }
        }

        return findings
    }
}
