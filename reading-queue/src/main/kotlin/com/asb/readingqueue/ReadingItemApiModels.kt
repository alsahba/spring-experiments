package com.asb.readingqueue

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.io.Serializable
import java.time.Instant

enum class ReadingStatus {
    BACKLOG,
    READING,
    COMPLETED,
}

enum class ReadingPriority {
    LOW,
    MEDIUM,
    HIGH,
}

data class CreateReadingItemRequest(
    @field:NotBlank
    @field:Size(max = 200)
    val title: String,
    @field:NotBlank
    @field:Size(max = 2_048)
    val url: String,
    val priority: ReadingPriority = ReadingPriority.MEDIUM,
    @field:Size(max = 5_000)
    val notes: String? = null,
)

data class UpdateReadingItemRequest(
    @field:NotBlank
    @field:Size(max = 200)
    val title: String,
    @field:NotBlank
    @field:Size(max = 2_048)
    val url: String,
    val priority: ReadingPriority,
    @field:Size(max = 5_000)
    val notes: String? = null,
)

data class ChangeReadingStatusRequest(
    @field:NotNull
    val status: ReadingStatus,
)

data class ReadingItemResponse(
    val id: Long,
    val title: String,
    val url: String,
    val status: ReadingStatus,
    val priority: ReadingPriority,
    val notes: String?,
    val createdAt: Instant,
    val completedAt: Instant?,
) : Serializable

data class ReadingItemPageResponse(
    val items: List<ReadingItemResponse>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
) : Serializable
