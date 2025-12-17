package ru.sv.audit.util.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.worker")
data class WorkerProperties(
    val enabled: Boolean,
    val fixedDelayMs: Long
)
