package com.asb.readingqueue

import org.hamcrest.Matchers.hasItem
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.cache.CacheManager
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@SpringBootTest
@AutoConfigureMockMvc
class ReadingItemIntegrationTest @Autowired constructor(
    private val mockMvc: MockMvc,
    private val service: ReadingItemService,
    private val repository: ReadingItemRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val cacheManager: CacheManager,
) : ReadingQueueIntegrationTest() {
    @BeforeEach
    fun clearCaches() {
        cacheManager.cacheNames.forEach { cacheManager.getCache(it)?.clear() }
    }

    @Test
    fun `creates and completes a reading item`() {
        val response =
            mockMvc.post("/api/reading-items") {
                contentType = MediaType.APPLICATION_JSON
                content =
                    """
                    {
                      "title": "Building Evolutionary Architectures",
                      "url": "https://example.com/evolutionary-architectures",
                      "priority": "HIGH"
                    }
                    """.trimIndent()
            }.andExpect {
                status { isCreated() }
                jsonPath("$.status") { value("BACKLOG") }
                jsonPath("$.priority") { value("HIGH") }
            }.andReturn()

        val id =
            Regex(""""id":(\d+)""")
                .find(response.response.contentAsString)
                ?.groupValues
                ?.get(1)
                ?.toLong()
                ?: error("Created response did not contain an id")

        mockMvc.patch("/api/reading-items/$id/status") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"status":"COMPLETED"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("COMPLETED") }
            jsonPath("$.completedAt") { exists() }
        }
    }

    @Test
    fun `lists data inserted by the test migration`() {
        mockMvc.get("/api/reading-items")
            .andExpect {
                status { isOk() }
                jsonPath("$.items[*].title") { value(hasItem("Test migration reading item")) }
            }
    }

    @Test
    fun `returns not found for an unknown reading item`() {
        mockMvc.get("/api/reading-items/999999")
            .andExpect {
                status { isNotFound() }
            }
    }

    @Test
    fun `caches individual reading items in redis`() {
        val created =
            service.create(
                CreateReadingItemRequest(
                    title = "Original title",
                    url = "https://example.com/cache-test",
                ),
            )

        val cached = service.findById(created.id)
        jdbcTemplate.update(
            "UPDATE reading_items SET title = ?, version = version + 1 WHERE id = ?",
            "Database title",
            created.id,
        )

        val fromCache = service.findById(created.id)
        assertEquals(cached.title, fromCache.title)

        cacheManager.getCache("reading-items")?.evict(created.id)
        val fromDatabase = service.findById(created.id)
        assertNotEquals(fromCache.title, fromDatabase.title)
        assertEquals("Database title", fromDatabase.title)

        repository.deleteById(created.id)
    }
}
