package ru.sv.audit.domain.scoring

import org.springframework.stereotype.Service
import ru.sv.audit.domain.enums.RiskLevel
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding

@Service
class ScoringService {

    fun calculate(findings: List<Finding>): ScoreResult {
        if (findings.isEmpty()) {
            return ScoreResult(100, RiskLevel.SAFE)
        }

        var score = 100
        var maxSeverity = Severity.INFO

        for (finding in findings) {
            val penalty = when (finding.severity) {
                Severity.CRITICAL -> 40
                Severity.HIGH -> 20
                Severity.MEDIUM -> 10
                Severity.LOW -> 5
                Severity.INFO -> 0
            }
            score -= penalty

            if (finding.severity.ordinal < maxSeverity.ordinal) {
                maxSeverity = finding.severity
            }
        }

        if (score < 0) score = 0

        val riskLevel = when {
            maxSeverity == Severity.CRITICAL -> RiskLevel.CRITICAL
            maxSeverity == Severity.HIGH -> RiskLevel.HIGH
            score < 50 -> RiskLevel.MEDIUM
            score < 80 -> RiskLevel.LOW
            else -> RiskLevel.SAFE
        }

        return ScoreResult(score, riskLevel)
    }
}

data class ScoreResult(
    val score: Int,
    val riskLevel: RiskLevel
)
