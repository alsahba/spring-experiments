package com.asb.demo

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class DemoApplicationTests : PostgresIntegrationTest() {

    @Test
    fun contextLoads() {
    }

}
