package dev.panuszewski.endlesstodo.infrastructure

import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryTodoSectionRepository : TodoSectionRepository {

    private val sections = MutableStateFlow<Map<TodoSectionId, TodoSection>>(emptyMap())

    override suspend fun getAll(): List<TodoSection> {
        return sections.value.values.toList()
    }

    override suspend fun getById(id: TodoSectionId): TodoSection? {
        return sections.value[id]
    }

    override suspend fun save(section: TodoSection) {
        sections.update { current ->
            current + (section.id to section)
        }
    }

    override suspend fun delete(id: TodoSectionId) {
        sections.update { current ->
            current - id
        }
    }

    override fun observeAll(): Flow<List<TodoSection>> {
        return sections.map { it.values.toList() }
    }

    override fun observeById(id: TodoSectionId): Flow<TodoSection?> {
        return sections.map { it[id] }
    }

    fun clear() {
        sections.value = emptyMap()
    }
}
