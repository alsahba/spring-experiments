package com.asb.readingqueue

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.NOT_FOUND)
class ReadingItemNotFoundException(
    id: Long,
) : RuntimeException("Reading item $id was not found")
