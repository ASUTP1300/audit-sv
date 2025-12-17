package ru.sv.audit.util.url

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import ru.sv.audit.api.error.InvalidUrlException

class UrlNormalizerTest {

    private val normalizer = UrlNormalizer()

    @Test
    fun `should normalize simple domain without scheme`() {
        val result = normalizer.normalize("example.com")
        assertEquals("https://example.com", result.normalizedUrl)
        assertEquals("example.com", result.host)
    }

    @Test
    fun `should normalize domain with https scheme`() {
        val result = normalizer.normalize("https://example.com")
        assertEquals("https://example.com", result.normalizedUrl)
        assertEquals("example.com", result.host)
    }

    @Test
    fun `should normalize domain with http scheme`() {
        val result = normalizer.normalize("http://example.com")
        assertEquals("http://example.com", result.normalizedUrl)
        assertEquals("example.com", result.host)
    }

    @Test
    fun `should lowercase host`() {
        val result = normalizer.normalize("https://EXAMPLE.com")
        assertEquals("https://example.com", result.normalizedUrl)
        assertEquals("example.com", result.host)
    }

    @Test
    fun `should preserve path and query`() {
        val result = normalizer.normalize("example.com/path?query=1")
        assertEquals("https://example.com/path?query=1", result.normalizedUrl)
        assertEquals("example.com", result.host)
    }

    @Test
    fun `should trim whitespace`() {
        val result = normalizer.normalize("  example.com  ")
        assertEquals("https://example.com", result.normalizedUrl)
        assertEquals("example.com", result.host)
    }

    @Test
    fun `should throw exception for empty string`() {
        assertThrows(InvalidUrlException::class.java) {
            normalizer.normalize("")
        }
    }

    @Test
    fun `should throw exception for blank string`() {
        assertThrows(InvalidUrlException::class.java) {
            normalizer.normalize("   ")
        }
    }

    @Test
    fun `should throw exception for invalid uri characters`() {
        assertThrows(InvalidUrlException::class.java) {
            normalizer.normalize("http://exa mple.com")
        }
    }

    @Test
    fun `should throw exception when host is missing`() {
        assertThrows(InvalidUrlException::class.java) {
            normalizer.normalize("http://")
        }
    }
}
