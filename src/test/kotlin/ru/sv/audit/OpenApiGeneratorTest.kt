package ru.sv.audit

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import java.io.File

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiGeneratorTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun generateOpenApiSpec() {
        val result = mockMvc.perform(get("/v3/api-docs"))
            .andReturn()
            .response
            .contentAsString

        val docsDir = File("docs")
        if (!docsDir.exists()) {
            docsDir.mkdir()
        }
        File("docs/openapi.json").writeText(result)
    }
}
