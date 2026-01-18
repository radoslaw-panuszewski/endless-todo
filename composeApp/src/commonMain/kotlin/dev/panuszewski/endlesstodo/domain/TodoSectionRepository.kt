package dev.panuszewski.endlesstodo.domain

import kotlinx.coroutines.flow.Flow

interface TodoSectionRepository {
    suspend fun getAll(): List<TodoSection>
    suspend fun getById(id: TodoSectionId): TodoSection?
    suspend fun save(section: TodoSection)
    suspend fun delete(id: TodoSectionId)
    fun observeAll(): Flow<List<TodoSection>>
    fun observeById(id: TodoSectionId): Flow<TodoSection?>
}
