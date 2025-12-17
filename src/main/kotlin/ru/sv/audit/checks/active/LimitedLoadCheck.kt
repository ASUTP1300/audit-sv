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
class LimitedLoadCheck(private val limits: ActiveLimitsProperties) : AuditCheck {

    override fun perform(context: AuditContext): List<Finding> {
        if (context.audit.mode != AuditMode.ACTIVE || !context.audit.consentActive) {
            return emptyList()
        }

        val targetUrl = context.audit.normalizedUrl
        val findings = mutableListOf<Finding>()
        val requestCount = 5 // Small number for "limited" load
        
        var successCount = 0
        var failureCount = 0
        
        for (i in 1..requestCount) {
            try {
                val url = URL(targetUrl)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 2000
                connection.readTimeout = 2000
                
                if (connection.responseCode in 200..399) {
                    successCount++
                } else {
                    failureCount++
                }
                
                // Rate limiting
                Thread.sleep((1000 / limits.maxRps).toLong())
                
            } catch (e: Exception) {
                failureCount++
            }
        }

        if (failureCount > 0) {
             findings.add(
                Finding(
                    code = "LOAD-STABILITY",
                    title = "Unstable Under Load",
                    category = FindingCategory.NETWORK,
                    severity = Severity.LOW,
                    description = "The server failed to respond to some requests during a limited load test ($failureCount out of $requestCount failed).",
                    recommendation = "Investigate server logs for errors and ensure sufficient resources are allocated.",
                    evidence = mapOf("success" to successCount, "failure" to failureCount)
                )
            )
        }

        return findings
    }
}
