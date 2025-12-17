package ru.sv.audit.checks.dns

import org.springframework.stereotype.Component
import ru.sv.audit.checks.core.AuditCheck
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.util.dns.DnsResolver

@Component
class SpfCheck(private val dnsResolver: DnsResolver) : AuditCheck {
    override fun perform(context: AuditContext): List<Finding> {
        val host = context.audit.host ?: return emptyList()
        val rootDomain = getRootDomain(host)

        val txtRecords = dnsResolver.getTxtRecords(rootDomain)

        val spfRecord = txtRecords.find { it.startsWith("v=spf1") }

        if (spfRecord == null) {
            return listOf(
                Finding(
                    code = "DNS-SPF-MISSING",
                    title = "SPF Record Missing",
                    category = FindingCategory.DNS,
                    severity = Severity.MEDIUM,
                    description = "No SPF record found for the domain. This makes it easier for attackers to spoof emails.",
                    recommendation = "Add a TXT record for SPF to your DNS settings."
                )
            )
        }

        if (spfRecord.contains("?all") || spfRecord.contains("+all")) {
             return listOf(
                Finding(
                    code = "DNS-SPF-PERMISSIVE",
                    title = "Permissive SPF Record",
                    category = FindingCategory.DNS,
                    severity = Severity.HIGH,
                    description = "The SPF record is too permissive ('?all' or '+all'). This allows any server to send emails on behalf of the domain.",
                    recommendation = "Use '-all' (fail) or '~all' (soft-fail) in your SPF record."
                )
            )
        }

        return emptyList()
    }

    private fun getRootDomain(host: String): String {
        val parts = host.split(".")
        if (parts.size <= 2) return host
        // Very naive implementation: assume last 2 parts are the domain (e.g. google.com, co.uk)
        // For a real app, use a proper TLD list or library.
        // For MVP, this is acceptable if we assume standard domains.
        // Better heuristic: if 2nd to last part is <= 3 chars, take 3 parts (e.g. co.uk)
        if (parts[parts.size - 2].length <= 3 && parts.size >= 3) {
            return parts.takeLast(3).joinToString(".")
        }
        return parts.takeLast(2).joinToString(".")
    }
}
