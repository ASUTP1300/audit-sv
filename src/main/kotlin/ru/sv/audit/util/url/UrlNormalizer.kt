package ru.sv.audit.util.url

import org.springframework.stereotype.Component
import ru.sv.audit.api.error.InvalidUrlException
import java.net.URI

@Component
class UrlNormalizer {

    fun normalize(input: String): NormalizedUrlResult {
        var url = input.trim()
        if (url.isEmpty()) {
            throw InvalidUrlException("URL cannot be empty")
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }

        val uri: URI
        try {
            uri = URI(url)
        } catch (e: Exception) {
            throw InvalidUrlException("Invalid URL format: ${e.message}")
        }

        val host = uri.host ?: throw InvalidUrlException("URL must have a host")
        val normalizedHost = host.lowercase()
        
        // Reconstruct URL with normalized host
        val normalizedUrl = URI(
            uri.scheme,
            uri.userInfo,
            normalizedHost,
            uri.port,
            uri.path,
            uri.query,
            uri.fragment
        ).toString()

        return NormalizedUrlResult(normalizedUrl, normalizedHost)
    }
}

data class NormalizedUrlResult(
    val normalizedUrl: String,
    val host: String
)
