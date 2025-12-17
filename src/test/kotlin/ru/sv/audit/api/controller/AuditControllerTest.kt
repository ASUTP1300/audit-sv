package ru.sv.audit.api.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import ru.sv.audit.api.dto.CreateAuditRequest
import ru.sv.audit.api.dto.CreateAuditResponse
import ru.sv.audit.api.dto.GetAuditResponse
import ru.sv.audit.api.dto.GetReportResponse
import ru.sv.audit.api.error.ActiveConsentRequiredException
import ru.sv.audit.api.error.AuditNotFoundException
import ru.sv.audit.api.error.InvalidUrlException
import ru.sv.audit.api.error.ReportNotReadyException
import ru.sv.audit.api.service.AuditApiService
import ru.sv.audit.domain.enums.AuditMode
import ru.sv.audit.domain.enums.AuditStatus
import java.time.OffsetDateTime
import java.util.UUID

@WebMvcTest(AuditController::class)
class AuditControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var auditApiService: AuditApiService

    @Test
    fun `should create audit`() {
        val request = CreateAuditRequest(
            url = "example.com",
            mode = AuditMode.PASSIVE,
            consentActive = false
        )
        val response = CreateAuditResponse(
            auditId = UUID.randomUUID(),
            status = AuditStatus.QUEUED,
            normalizedUrl = "https://example.com"
        )

        `when`(auditApiService.createAudit(request)).thenReturn(response)

        mockMvc.perform(
            post("/audits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.auditId").value(response.auditId.toString()))
            .andExpect(jsonPath("$.status").value("QUEUED"))
            .andExpect(jsonPath("$.normalizedUrl").value("https://example.com"))
    }

    @Test
    fun `should return 400 when creating audit with invalid url`() {
        val request = CreateAuditRequest(
            url = "",
            mode = AuditMode.PASSIVE,
            consentActive = false
        )

        mockMvc.perform(
            post("/audits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `should return 400 when service throws InvalidUrlException`() {
        val request = CreateAuditRequest(
            url = "invalid-url",
            mode = AuditMode.PASSIVE,
            consentActive = false
        )
        `when`(auditApiService.createAudit(request)).thenThrow(InvalidUrlException("Invalid URL"))

        mockMvc.perform(
            post("/audits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
            .andExpect(jsonPath("$.message").value("Invalid URL"))
    }

    @Test
    fun `should return 400 when active consent required`() {
        val request = CreateAuditRequest(
            url = "example.com",
            mode = AuditMode.ACTIVE,
            consentActive = false
        )
        `when`(auditApiService.createAudit(request)).thenThrow(ActiveConsentRequiredException())

        mockMvc.perform(
            post("/audits")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.message").value("Active consent is required for an ACTIVE audit mode."))
    }

    @Test
    fun `should get audit`() {
        val auditId = UUID.randomUUID()
        val response = GetAuditResponse(
            id = auditId,
            createdAt = OffsetDateTime.now(),
            updatedAt = OffsetDateTime.now(),
            status = AuditStatus.QUEUED,
            mode = AuditMode.PASSIVE,
            targetUrl = "example.com",
            normalizedUrl = "https://example.com",
            finalUrl = null,
            host = "example.com",
            consentActive = false,
            score = null,
            riskLevel = null,
            errorCode = null,
            errorMessage = null,
            findings = emptyList()
        )

        `when`(auditApiService.getAudit(auditId)).thenReturn(response)

        mockMvc.perform(get("/audits/$auditId"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(auditId.toString()))
            .andExpect(jsonPath("$.status").value("QUEUED"))
    }

    @Test
    fun `should return 404 when audit not found`() {
        val auditId = UUID.randomUUID()
        `when`(auditApiService.getAudit(auditId)).thenThrow(AuditNotFoundException(auditId))

        mockMvc.perform(get("/audits/$auditId"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.code").value("NOT_FOUND"))
    }

    @Test
    fun `should get report in HTML by default`() {
        val auditId = UUID.randomUUID()
        val response = GetReportResponse(
            auditId = auditId,
            format = "HTML",
            content = "<h1>Report</h1>",
            generatedAt = OffsetDateTime.now()
        )

        `when`(auditApiService.getReport(auditId, "HTML")).thenReturn(response)

        mockMvc.perform(get("/audits/$auditId/report"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.format").value("HTML"))
    }

    @Test
    fun `should get report in MARKDOWN`() {
        val auditId = UUID.randomUUID()
        val response = GetReportResponse(
            auditId = auditId,
            format = "MARKDOWN",
            content = "# Report",
            generatedAt = OffsetDateTime.now()
        )

        `when`(auditApiService.getReport(auditId, "MARKDOWN")).thenReturn(response)

        mockMvc.perform(get("/audits/$auditId/report").param("format", "MARKDOWN"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.format").value("MARKDOWN"))
    }

    @Test
    fun `should return 409 when report not ready`() {
        val auditId = UUID.randomUUID()
        `when`(auditApiService.getReport(auditId, "HTML")).thenThrow(ReportNotReadyException(auditId))

        mockMvc.perform(get("/audits/$auditId/report"))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.code").value("CONFLICT"))
    }

    @Test
    fun `should return 404 when getting report for non-existent audit`() {
        val auditId = UUID.randomUUID()
        `when`(auditApiService.getReport(auditId, "HTML")).thenThrow(AuditNotFoundException(auditId))

        mockMvc.perform(get("/audits/$auditId/report"))
            .andExpect(status().isNotFound)
    }
}
