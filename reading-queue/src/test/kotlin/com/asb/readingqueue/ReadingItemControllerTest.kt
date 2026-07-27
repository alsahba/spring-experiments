package com.asb.readingqueue

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import java.time.Instant
import kotlin.test.assertEquals

@WebMvcTest(ReadingItemController::class)
@Import(ReadingItemController::class, ReadingItemControllerTest.FakeServiceConfiguration::class)
class ReadingItemControllerTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val service: FakeReadingItemService,
) {
    @BeforeEach
    fun resetFakeService() {
        service.reset()
    }

    @Test
    fun `creates a reading item`() {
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

        assertEquals("Domain-Driven Design", service.createdRequest?.title)
    }

    @Test
    fun `rejects an invalid create request`() {
        mockMvc.post("/api/reading-items") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title":"","url":""}"""
        }.andExpect {
            status { isBadRequest() }
        }

        assertEquals(null, service.createdRequest)
    }

    @Test
    fun `lists and filters reading items`() {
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

        assertEquals(FindAllCall(ReadingStatus.READING, ReadingPriority.HIGH, 2, 10), service.findAllCall)
    }

    @Test
    fun `changes reading status`() {
        mockMvc.patch("/api/reading-items/42/status") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"status":"COMPLETED"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("COMPLETED") }
            jsonPath("$.completedAt") { value("2026-07-27T10:00:00Z") }
        }

        assertEquals(ReadingStatus.COMPLETED, service.changedStatus?.status)
    }

    @Test
    fun `deletes a reading item`() {
        mockMvc.delete("/api/reading-items/42")
            .andExpect {
                status { isNoContent() }
            }

        assertEquals(42, service.deletedId)
    }

    @TestConfiguration
    class FakeServiceConfiguration {
        @Bean
        fun readingItemService() = FakeReadingItemService()
    }
}

data class FindAllCall(
    val status: ReadingStatus?,
    val priority: ReadingPriority?,
    val page: Int,
    val size: Int,
)

class FakeReadingItemService : ReadingItemService {
    var createdRequest: CreateReadingItemRequest? = null
    var findAllCall: FindAllCall? = null
    var changedStatus: ChangeReadingStatusRequest? = null
    var deletedId: Long? = null

    fun reset() {
        createdRequest = null
        findAllCall = null
        changedStatus = null
        deletedId = null
    }

    override fun create(request: CreateReadingItemRequest): ReadingItemResponse {
        createdRequest = request
        return response(priority = request.priority)
    }

    override fun findAll(
        status: ReadingStatus?,
        priority: ReadingPriority?,
        page: Int,
        size: Int,
    ): ReadingItemPageResponse {
        findAllCall = FindAllCall(status, priority, page, size)
        return ReadingItemPageResponse(
            items = listOf(response(status = status ?: ReadingStatus.BACKLOG, priority = priority ?: ReadingPriority.MEDIUM)),
            page = page,
            size = size,
            totalElements = 1,
            totalPages = 1,
        )
    }

    override fun findById(id: Long): ReadingItemResponse = response()

    override fun update(id: Long, request: UpdateReadingItemRequest): ReadingItemResponse =
        response(priority = request.priority)

    override fun changeStatus(id: Long, request: ChangeReadingStatusRequest): ReadingItemResponse {
        changedStatus = request
        return response(status = request.status)
    }

    override fun delete(id: Long) {
        deletedId = id
    }

    private fun response(
        status: ReadingStatus = ReadingStatus.BACKLOG,
        priority: ReadingPriority = ReadingPriority.HIGH,
    ) = ReadingItemResponse(
        id = 42,
        title = "Domain-Driven Design",
        url = "https://example.com/ddd",
        status = status,
        priority = priority,
        notes = "Read chapter four",
        createdAt = Instant.parse("2026-07-27T09:00:00Z"),
        completedAt = if (status == ReadingStatus.COMPLETED) Instant.parse("2026-07-27T10:00:00Z") else null,
    )
}
