package com.asb.springexperiments.test

import com.asb.springexperiments.PostgresIntegrationTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

@SpringBootTest
@AutoConfigureMockMvc
class TestEntityIntegrationTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val repository: TestEntityRepository,
) : PostgresIntegrationTest() {
    @BeforeEach
    fun setUp() {
        repository.deleteAll()
    }

    @Test
    fun `creates and lists test entities using postgresql`() {
        mockMvc.post("/api/test-entities") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name":"integration-test"}"""
        }
            .andExpect {
                status { isCreated() }
                jsonPath("$.id") { isNumber() }
                jsonPath("$.name") { value("integration-test") }
            }

        mockMvc.get("/api/test-entities")
            .andExpect {
                status { isOk() }
                jsonPath("$[0].id") { isNumber() }
                jsonPath("$[0].name") { value("integration-test") }
            }
    }

    @Test
    fun `rejects blank test entity names`() {
        mockMvc.post("/api/test-entities") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"name":""}"""
        }
            .andExpect {
                status { isBadRequest() }
            }
    }
}
