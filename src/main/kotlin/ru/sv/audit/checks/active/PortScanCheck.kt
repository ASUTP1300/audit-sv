package ru.sv.audit.checks.active

import org.springframework.stereotype.Component
import ru.sv.audit.checks.core.AuditCheck
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.util.config.ActiveLimitsProperties
import java.net.InetSocketAddress
import java.net.Socket

@Component
class PortScanCheck(private val limits: ActiveLimitsProperties) : AuditCheck {

    private val commonPorts = listOf(21, 22, 23, 25, 53, 80, 110, 143, 443, 465, 587, 993, 995, 3306, 5432, 8080)

    override fun perform(context: AuditContext): List<Finding> {
        if (context.audit.mode != AuditMode.ACTIVE || !context.audit.consentActive) {
            return emptyList()
        }

        val host = context.audit.host ?: return emptyList()
        val findings = mutableListOf<Finding>()
        val portsToScan = commonPorts.take(limits.maxPorts)

        for (port in portsToScan) {
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), 2000)
                    findings.add(
                        Finding(
                            code = "PORT-OPEN",
                            title = "Common Port Open: $port",
                            category = FindingCategory.NETWORK,
                            severity = Severity.INFO,
                            description = "Port $port is open on the server. This is for informational purposes.",
                            recommendation = "Ensure that only necessary ports are open to the public.",
                            evidence = mapOf("port" to port)
                        )
                    )
                }
            } catch (e: Exception) {
                // Port is likely closed, which is good.
            }
        }
        return findings
    }
}
