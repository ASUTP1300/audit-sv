package ru.sv.audit.util.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.active")
data class ActiveLimitsProperties(
    val maxPorts: Int,
    val maxParams: Int,
    val maxRps: Int,
    val durationSeconds: Int
)
