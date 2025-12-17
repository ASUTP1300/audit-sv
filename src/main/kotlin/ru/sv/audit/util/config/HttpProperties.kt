package ru.sv.audit.util.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.http")
data class HttpProperties(
    val connectTimeoutMs: Int,
    val readTimeoutMs: Int,
    val maxResponseBytes: Long
)
