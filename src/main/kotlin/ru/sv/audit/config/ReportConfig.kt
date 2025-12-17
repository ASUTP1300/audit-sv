package ru.sv.audit.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.sv.report.service.GostReportGenerator
import ru.sv.report.service.impl.GostReportGeneratorImpl

@Configuration
class ReportConfig {

    @Bean
    fun gostReportGenerator(): GostReportGenerator {
        return GostReportGeneratorImpl()
    }
}
