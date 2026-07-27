package com.asb.readingqueue

import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.CachePut
import org.springframework.cache.annotation.Cacheable
import org.springframework.cache.annotation.Caching
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class ReadingItemService(
    private val repository: ReadingItemRepository,
) {
    @Transactional
    @CacheEvict(cacheNames = [READING_ITEM_PAGES_CACHE], allEntries = true)
    fun create(request: CreateReadingItemRequest): ReadingItemResponse =
        repository.save(
            ReadingItemEntity(
                title = request.title.trim(),
                url = request.url.trim(),
                priority = request.priority,
                notes = request.notes?.trim(),
            ),
        ).toResponse()

    @Transactional(readOnly = true)
    @Cacheable(
        cacheNames = [READING_ITEM_PAGES_CACHE],
        key = "'status=' + #status + ';priority=' + #priority + ';page=' + #page + ';size=' + #size",
    )
    fun findAll(
        status: ReadingStatus?,
        priority: ReadingPriority?,
        page: Int,
        size: Int,
    ): ReadingItemPageResponse {
        val result =
            repository.findAllFiltered(
                status = status,
                priority = priority,
                pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")),
            )

        return ReadingItemPageResponse(
            items = result.content.map { it.toResponse() },
            page = result.number,
            size = result.size,
            totalElements = result.totalElements,
            totalPages = result.totalPages,
        )
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = [READING_ITEMS_CACHE], key = "#id")
    fun findById(id: Long): ReadingItemResponse =
        findEntity(id).toResponse()

    @Transactional
    @Caching(
        put = [CachePut(cacheNames = [READING_ITEMS_CACHE], key = "#id")],
        evict = [CacheEvict(cacheNames = [READING_ITEM_PAGES_CACHE], allEntries = true)],
    )
    fun update(id: Long, request: UpdateReadingItemRequest): ReadingItemResponse {
        val entity = findEntity(id)
        entity.title = request.title.trim()
        entity.url = request.url.trim()
        entity.priority = request.priority
        entity.notes = request.notes?.trim()
        return repository.save(entity).toResponse()
    }

    @Transactional
    @Caching(
        put = [CachePut(cacheNames = [READING_ITEMS_CACHE], key = "#id")],
        evict = [CacheEvict(cacheNames = [READING_ITEM_PAGES_CACHE], allEntries = true)],
    )
    fun changeStatus(id: Long, request: ChangeReadingStatusRequest): ReadingItemResponse {
        val entity = findEntity(id)
        entity.status = request.status
        entity.completedAt =
            when (request.status) {
                ReadingStatus.COMPLETED -> entity.completedAt ?: Instant.now()
                else -> null
            }
        return repository.save(entity).toResponse()
    }

    @Transactional
    @Caching(
        evict = [
            CacheEvict(cacheNames = [READING_ITEMS_CACHE], key = "#id"),
            CacheEvict(cacheNames = [READING_ITEM_PAGES_CACHE], allEntries = true),
        ],
    )
    fun delete(id: Long) {
        repository.delete(findEntity(id))
    }

    private fun findEntity(id: Long): ReadingItemEntity =
        repository.findById(id)
            .orElseThrow { ReadingItemNotFoundException(id) }
}

private fun ReadingItemEntity.toResponse() =
    ReadingItemResponse(
        id = requireNotNull(id),
        title = title,
        url = url,
        status = status,
        priority = priority,
        notes = notes,
        createdAt = createdAt,
        completedAt = completedAt,
    )

private const val READING_ITEMS_CACHE = "reading-items"
private const val READING_ITEM_PAGES_CACHE = "reading-item-pages"
