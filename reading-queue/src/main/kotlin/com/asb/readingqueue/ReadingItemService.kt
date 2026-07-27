package com.asb.readingqueue

interface ReadingItemService {
    fun create(request: CreateReadingItemRequest): ReadingItemResponse

    fun findAll(
        status: ReadingStatus?,
        priority: ReadingPriority?,
        page: Int,
        size: Int,
    ): ReadingItemPageResponse

    fun findById(id: Long): ReadingItemResponse

    fun update(id: Long, request: UpdateReadingItemRequest): ReadingItemResponse

    fun changeStatus(id: Long, request: ChangeReadingStatusRequest): ReadingItemResponse

    fun delete(id: Long)
}
