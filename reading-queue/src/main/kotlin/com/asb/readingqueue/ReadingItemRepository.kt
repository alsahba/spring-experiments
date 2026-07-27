package com.asb.readingqueue

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface ReadingItemRepository : JpaRepository<ReadingItemEntity, Long> {
    @Query(
        """
        SELECT item
        FROM ReadingItemEntity item
        WHERE (:status IS NULL OR item.status = :status)
          AND (:priority IS NULL OR item.priority = :priority)
        """,
    )
    fun findAllFiltered(
        status: ReadingStatus?,
        priority: ReadingPriority?,
        pageable: Pageable,
    ): Page<ReadingItemEntity>
}
