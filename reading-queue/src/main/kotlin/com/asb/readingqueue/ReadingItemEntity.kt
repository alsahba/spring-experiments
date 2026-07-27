package com.asb.readingqueue

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Version
import java.time.Instant

@Entity
@Table(name = "reading_items")
class ReadingItemEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,
    var title: String,
    var url: String,
    @Enumerated(EnumType.STRING)
    var status: ReadingStatus = ReadingStatus.BACKLOG,
    @Enumerated(EnumType.STRING)
    var priority: ReadingPriority = ReadingPriority.MEDIUM,
    var notes: String? = null,
    val createdAt: Instant = Instant.now(),
    var completedAt: Instant? = null,
    @Version
    var version: Long = 0,
)
