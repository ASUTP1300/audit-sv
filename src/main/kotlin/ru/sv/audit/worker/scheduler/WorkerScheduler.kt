package ru.sv.audit.worker.scheduler

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import ru.sv.audit.util.config.WorkerProperties
import ru.sv.audit.worker.service.AuditJobService

@Component
class WorkerScheduler(
    private val auditJobService: AuditJobService,
    private val workerProperties: WorkerProperties
) {
    private val logger = LoggerFactory.getLogger(WorkerScheduler::class.java)

    @Scheduled(fixedDelayString = "\${app.worker.fixedDelayMs}")
    fun tick() {
        if (!workerProperties.enabled) {
            return
        }
        try {
            auditJobService.tickOnce()
        } catch (e: Exception) {
            logger.error("Error in worker tick", e)
        }
    }
}
