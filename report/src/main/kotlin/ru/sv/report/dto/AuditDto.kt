package ru.sv.report.dto;

data class AuditDto(
        val id: String,
        val createdAt: String,
        val updatedAt: String,
        val status: String,
        val mode: String,
        val targetUrl: String,
        val host: String,
        val score: Int,
        val riskLevel: RiskLevel,
        val findings: List<FindingDto>
)

enum class RiskLevel { LOW, MEDIUM, HIGH, CRITICAL }

data class FindingDto(
        val code: String,
        val title: String,
        val category: String,
        val severity: Severity
)

enum class Severity { INFO, LOW, MEDIUM, HIGH, CRITICAL }