package com.asb.readingqueue

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching

@EnableCaching
@SpringBootApplication
class ReadingQueueApplication

fun main(args: Array<String>) {
    runApplication<ReadingQueueApplication>(*args)
}
