package ru.sv.report.service

import ru.sv.report.dto.AuditDto


interface GostReportGenerator {
    /** Возвращает DOCX как bytes (удобно отдавать по HTTP или сохранять). */
    fun generate(dto: AuditDto): ByteArray
}