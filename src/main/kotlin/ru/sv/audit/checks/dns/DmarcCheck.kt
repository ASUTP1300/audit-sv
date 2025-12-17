package ru.sv.audit.checks.dns

import org.springframework.stereotype.Component
import ru.sv.audit.checks.core.AuditCheck
import ru.sv.audit.checks.core.AuditContext
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding
import ru.sv.audit.util.dns.DnsResolver

@Component
class DmarcCheck(private val dnsResolver: DnsResolver) : AuditCheck {
    override fun perform(context: AuditContext): List<Finding> {
        val host = context.audit.host ?: return emptyList()
        val rootDomain = getRootDomain(host)

        val dmarcDomain = "_dmarc.$rootDomain"
        val txtRecords = dnsResolver.getTxtRecords(dmarcDomain)

        val dmarcRecord = txtRecords.find { it.startsWith("v=DMARC1") }

        if (dmarcRecord == null) {
            return listOf(
                Finding(
                    code = "DNS-DMARC-MISSING",
                    title = "DMARC Record Missing",
                    category = FindingCategory.DNS,
                    severity = Severity.MEDIUM,
                    description = "No DMARC record found. DMARC helps prevent email spoofing and phishing.",
                    recommendation = "Add a DMARC TXT record to your DNS settings at '_dmarc.$rootDomain'."
                )
            )
        }

        if (dmarcRecord.contains("p=none")) {
             return listOf(
                Finding(
                    code = "DNS-DMARC-POLICY-NONE",
                    title = "DMARC Policy is 'none'",
                    category = FindingCategory.DNS,
                    severity = Severity.LOW,
                    description = "The DMARC policy is set to 'none', which means no action is taken on failing emails. This is good for monitoring but does not provide protection.",
                    recommendation = "Change the DMARC policy to 'quarantine' or 'reject' after a monitoring period."
                )
            )
        }

        return emptyList()
    }

    private fun getRootDomain(host: String): String {
        val parts = host.split(".")
        if (parts.size <= 2) return host
        if (parts[parts.size - 2].length <= 3 && parts.size >= 3) {
            return parts.takeLast(3).joinToString(".")
        }
        return parts.takeLast(2).joinToString(".")
    }
}
