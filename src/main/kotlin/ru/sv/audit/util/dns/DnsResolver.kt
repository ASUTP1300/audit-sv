package ru.sv.audit.util.dns

import org.springframework.stereotype.Component
import java.net.InetAddress
import javax.naming.directory.InitialDirContext

@Component
class DnsResolver {

    fun getTxtRecords(domain: String): List<String> {
        val records = mutableListOf<String>()
        try {
            val dirContext = InitialDirContext()
            val attributes = dirContext.getAttributes("dns:/$domain", arrayOf("TXT"))
            val txtAttribute = attributes.get("TXT")

            if (txtAttribute != null) {
                val namingEnumeration = txtAttribute.all
                while (namingEnumeration.hasMore()) {
                    records.add(namingEnumeration.next().toString())
                }
            }
        } catch (e: Exception) {
            // Log or handle exception if needed, but for now return empty list on failure
        }
        return records
    }

    fun resolveIp(domain: String): String? {
        return try {
            InetAddress.getByName(domain).hostAddress
        } catch (e: Exception) {
            null
        }
    }
}
