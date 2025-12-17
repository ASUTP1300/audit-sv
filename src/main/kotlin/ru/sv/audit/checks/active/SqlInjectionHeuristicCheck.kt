package ru.sv.audit.checks.active

import org.springframework.stereotype.Component
import ru.sv.audit.checks.core.AuditCheck
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.util.config.ActiveLimitsProperties
import java.net.HttpURLConnection
import java.net.URL

@Component
class SqlInjectionHeuristicCheck(private val limits: ActiveLimitsProperties) : AuditCheck {

    private val payloads = listOf(
        "' OR '1'='1",
        "\" OR \"1\"=\"1",
        "' OR 1=1 --",
        "\" OR 1=1 --"
    )

    override fun perform(context: AuditContext): List<Finding> {
        if (context.audit.mode != AuditMode.ACTIVE || !context.audit.consentActive) {
            return emptyList()
        }

        val targetUrl = context.audit.normalizedUrl
        if (!targetUrl.contains("?")) {
            return emptyList() // Only check URLs with query parameters
        }

        val findings = mutableListOf<Finding>()
        val baseUrl = targetUrl.substringBefore("?")
        val queryParams = targetUrl.substringAfter("?").split("&")

        // Limit the number of parameters we test to avoid excessive load
        val paramsToTest = queryParams.take(limits.maxParams)

        for (param in paramsToTest) {
            val (key, value) = if (param.contains("=")) param.split("=", limit = 2) else listOf(param, "")
            
            for (payload in payloads) {
                try {
                    // Construct URL with payload
                    // Note: In a real scanner, we would need proper URL encoding handling
                    val testUrlString = "$baseUrl?$key=$value$payload"
                    val url = URL(testUrlString)
                    
                    val connection = url.openConnection() as HttpURLConnection
                    connection.requestMethod = "GET"
                    connection.connectTimeout = 3000
                    connection.readTimeout = 3000
                    connection.connect()

                    val responseCode = connection.responseCode
                    
                    // Heuristic: If we get a 500 error, it MIGHT be SQL injection
                    if (responseCode == 500) {
                        findings.add(
                            Finding(
                                code = "SQLI-HEURISTIC",
                                title = "Possible SQL Injection",
                                category = FindingCategory.VULNERABILITY,
                                severity = Severity.HIGH,
                                description = "The server returned a 500 error when a SQL injection payload was injected into parameter '$key'. This suggests a potential vulnerability.",
                                recommendation = "Review the code handling the '$key' parameter and ensure proper input validation and parameterized queries are used.",
                                evidence = mapOf("payload" to payload, "url" to testUrlString)
                            )
                        )
                        break // Found one for this param, move to next
                    }
                    
                    // Rate limiting
                    Thread.sleep((1000 / limits.maxRps).toLong())

                } catch (e: Exception) {
                    // Ignore connection errors
                }
            }
        }

        return findings
    }
}
