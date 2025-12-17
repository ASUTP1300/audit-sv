package ru.sv.audit.api.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import ru.sv.audit.api.dto.CreateAuditRequest
import ru.sv.audit.api.dto.CreateAuditResponse
import ru.sv.audit.api.dto.GetAuditResponse
import ru.sv.audit.api.dto.GetReportResponse
import ru.sv.audit.api.service.AuditApiService
import java.util.UUID

@RestController
@RequestMapping("/audits")
class AuditController(
    private val auditApiService: AuditApiService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createAudit(@Valid @RequestBody request: CreateAuditRequest): CreateAuditResponse {
        return auditApiService.createAudit(request)
    }

    @GetMapping("/{id}")
    fun getAudit(@PathVariable id: UUID): GetAuditResponse {
        return auditApiService.getAudit(id)
    }

    @GetMapping("/{id}/report")
    fun getReport(
        @PathVariable id: UUID,
        @RequestParam(defaultValue = "HTML") format: String
    ): GetReportResponse {
        return auditApiService.getReport(id, format)
    }
}
