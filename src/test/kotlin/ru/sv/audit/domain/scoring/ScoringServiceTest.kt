package ru.sv.audit.domain.scoring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import ru.sv.audit.domain.enums.FindingCategory
import ru.sv.audit.domain.enums.RiskLevel
import ru.sv.audit.domain.enums.Severity
import ru.sv.audit.domain.model.Finding

class ScoringServiceTest {

    private val scoringService = ScoringService()

    @Test
    fun `should return 100 and SAFE when no findings`() {
        val result = scoringService.calculate(emptyList())
        assertEquals(100, result.score)
        assertEquals(RiskLevel.SAFE, result.riskLevel)
    }

    @Test
    fun `should return CRITICAL risk when critical finding exists`() {
        val findings = listOf(
            createFinding(Severity.CRITICAL)
        )
        val result = scoringService.calculate(findings)
        assertEquals(60, result.score) // 100 - 40
        assertEquals(RiskLevel.CRITICAL, result.riskLevel)
    }

    @Test
    fun `should return HIGH risk when high finding exists`() {
        val findings = listOf(
            createFinding(Severity.HIGH)
        )
        val result = scoringService.calculate(findings)
        assertEquals(80, result.score) // 100 - 20
        assertEquals(RiskLevel.HIGH, result.riskLevel)
    }

    @Test
    fun `should calculate score correctly with multiple findings`() {
        val findings = listOf(
            createFinding(Severity.MEDIUM), // -10
            createFinding(Severity.LOW),    // -5
            createFinding(Severity.INFO)    // -0
        )
        val result = scoringService.calculate(findings)
        assertEquals(85, result.score) // 100 - 10 - 5 - 0
        assertEquals(RiskLevel.LOW, result.riskLevel) // Score >= 80 is LOW (if max severity is not higher)
    }

    @Test
    fun `should cap score at 0`() {
        val findings = listOf(
            createFinding(Severity.CRITICAL),
            createFinding(Severity.CRITICAL),
            createFinding(Severity.CRITICAL)
        )
        val result = scoringService.calculate(findings)
        assertEquals(0, result.score)
        assertEquals(RiskLevel.CRITICAL, result.riskLevel)
    }

    @Test
    fun `should determine risk level based on score if severity is low`() {
        // 6 medium findings = -60 points -> score 40
        val findings = List(6) { createFinding(Severity.MEDIUM) }
        val result = scoringService.calculate(findings)
        assertEquals(40, result.score)
        assertEquals(RiskLevel.MEDIUM, result.riskLevel) // Score < 50 is MEDIUM
    }

    private fun createFinding(severity: Severity): Finding {
        return Finding(
            code = "TEST",
            title = "Test Finding",
            category = FindingCategory.NETWORK,
            severity = severity,
            description = "Test",
            recommendation = "Test"
        )
    }
}
