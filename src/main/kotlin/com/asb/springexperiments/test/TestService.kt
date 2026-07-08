package com.asb.springexperiments.test

import jakarta.validation.constraints.NotBlank
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TestService(
    private val repository: TestEntityRepository,
) {
    @Transactional
    fun create(request: CreateTestEntityRequest): TestEntityResponse {
        val entity = repository.save(TestEntity(name = request.name))
        return entity.toResponse()
    }

    @Transactional(readOnly = true)
    fun findAll(): List<TestEntityResponse> =
        repository.findAll()
            .map { it.toResponse() }
}

data class CreateTestEntityRequest(
    @field:NotBlank
    val name: String,
)

data class TestEntityResponse(
    val id: Long,
    val name: String,
)

private fun TestEntity.toResponse() =
    TestEntityResponse(
        id = requireNotNull(id),
        name = name,
    )
