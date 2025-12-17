package ru.sv.audit.api.error

import java.util.UUID

class ReportNotReadyException(id: UUID) : RuntimeException("Report not ready for audit: $id")
