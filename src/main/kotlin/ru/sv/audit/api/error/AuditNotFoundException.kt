package ru.sv.audit.api.error

import java.util.UUID

class AuditNotFoundException(id: UUID) : RuntimeException("Audit not found: $id")
