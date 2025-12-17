package ru.sv.audit.api.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.sv.audit.api.dto.CreateAuditRequest
import ru.sv.audit.api.dto.GetAuditResponse
import ru.sv.audit.api.service.AuditApiService
import ru.sv.audit.worker.service.AuditExecutionService

@RestController
@RequestMapping("/sync-audits")
class SyncAuditController(
    private val auditApiService: AuditApiService,
    private val auditExecutionService: AuditExecutionService
) {

    @PostMapping
    fun createAndRunSyncAudit(@RequestBody request: CreateAuditRequest): GetAuditResponse {
        // 1. Create the audit record
        val createResponse = auditApiService.createAudit(request)
        val auditId = createResponse.auditId

        // 2. Immediately execute the audit
        auditExecutionService.executeAudit(auditId)

        // 3. Return the full result
        return auditApiService.getAudit(auditId)
    }

    @PostMapping("/report")
    fun createAndRunSyncAuditReport(@RequestBody request: CreateAuditRequest): ResponseEntity<ByteArray> {
        return auditApiService.createAndRunSyncAuditReport(request)
    }
}
