package com.asb.readingqueue

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.cache.concurrent.ConcurrentMapCacheManager
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.mockito.Mockito
import java.time.Instant

@WebMvcTest(ReadingItemController::class)
@Import(ReadingItemController::class, ReadingItemControllerTest.CacheConfiguration::class)
class ReadingItemControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
) {
    @MockitoBean
    private lateinit var service: ReadingItemService

    @Test
    fun `creates a reading item`() {
        val expectedRequest =
            CreateReadingItemRequest(
                title = "Domain-Driven Design",
                url = "https://example.com/ddd",
                priority = ReadingPriority.HIGH,
                notes = "Read chapter four",
            )
        Mockito.`when`(service.create(expectedRequest))
            .thenReturn(readingItemResponse())

        mockMvc.post("/api/reading-items") {
            contentType = MediaType.APPLICATION_JSON
            content =
                """
                {
                  "title": "Domain-Driven Design",
                  "url": "https://example.com/ddd",
                  "priority": "HIGH",
                  "notes": "Read chapter four"
                }
                """.trimIndent()
        }.andExpect {
            status { isCreated() }
            jsonPath("$.id") { value(42) }
            jsonPath("$.title") { value("Domain-Driven Design") }
            jsonPath("$.status") { value("BACKLOG") }
            jsonPath("$.priority") { value("HIGH") }
        }

        Mockito.verify(service).create(expectedRequest)
    }

    @Test
    fun `rejects an invalid create request`() {
        mockMvc.post("/api/reading-items") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title":"","url":""}"""
        }.andExpect {
            status { isBadRequest() }
        }

        Mockito.verifyNoInteractions(service)
    }

    @Test
    fun `lists and filters reading items`() {
        Mockito.`when`(
            service.findAll(
                ReadingStatus.READING,
                ReadingPriority.HIGH,
                2,
                10,
            ),
        ).thenReturn(
            ReadingItemPageResponse(
                items = listOf(readingItemResponse(status = ReadingStatus.READING)),
                page = 2,
                size = 10,
                totalElements = 1,
                totalPages = 1,
            ),
        )

        mockMvc.get("/api/reading-items") {
            param("status", "READING")
            param("priority", "HIGH")
            param("page", "2")
            param("size", "10")
        }.andExpect {
            status { isOk() }
            jsonPath("$.items[0].id") { value(42) }
            jsonPath("$.page") { value(2) }
            jsonPath("$.size") { value(10) }
            jsonPath("$.totalElements") { value(1) }
        }

        Mockito.verify(service).findAll(ReadingStatus.READING, ReadingPriority.HIGH, 2, 10)
    }

    @Test
    fun `changes reading status`() {
        val expectedRequest = ChangeReadingStatusRequest(ReadingStatus.COMPLETED)
        Mockito.`when`(
            service.changeStatus(
                42L,
                expectedRequest,
            ),
        ).thenReturn(readingItemResponse(status = ReadingStatus.COMPLETED))

        mockMvc.patch("/api/reading-items/42/status") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"status":"COMPLETED"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("COMPLETED") }
            jsonPath("$.completedAt") { value("2026-07-27T10:00:00Z") }
        }

        Mockito.verify(service).changeStatus(42, expectedRequest)
    }

    @Test
    fun `deletes a reading item`() {
        mockMvc.delete("/api/reading-items/42")
            .andExpect {
                status { isNoContent() }
            }

        Mockito.verify(service).delete(42)
    }

    @TestConfiguration
    class CacheConfiguration {
        @Bean
        fun cacheManager() = ConcurrentMapCacheManager()
    }
}

private fun readingItemResponse(
    status: ReadingStatus = ReadingStatus.BACKLOG,
) = ReadingItemResponse(
    id = 42,
    title = "Domain-Driven Design",
    url = "https://example.com/ddd",
    status = status,
    priority = ReadingPriority.HIGH,
    notes = "Read chapter four",
    createdAt = Instant.parse("2026-07-27T09:00:00Z"),
    completedAt = if (status == ReadingStatus.COMPLETED) Instant.parse("2026-07-27T10:00:00Z") else null,
)
