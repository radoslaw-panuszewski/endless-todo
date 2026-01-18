package dev.panuszewski.endlesstodo.infrastructure

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import dev.panuszewski.endlesstodo.TodoItemEntity
import dev.panuszewski.endlesstodo.TodoSectionEntity
import dev.panuszewski.endlesstodo.db.AppDatabase
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoItem
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

class SqlDelightTodoSectionRepository(
    private val database: AppDatabase
) : TodoSectionRepository {

    override suspend fun getAll(): List<TodoSection> = withContext(Dispatchers.Default) {
        val sectionEntities = database.schemaQueries.selectAllSections().executeAsList()
        sectionEntities.map { entity ->
            val items = database.schemaQueries.selectItemsBySection(entity.id).executeAsList()
            entity.toDomain(items)
        }
    }

    override suspend fun getById(id: TodoSectionId): TodoSection? = withContext(Dispatchers.Default) {
        val entity = database.schemaQueries.selectSectionById(id.value).executeAsOneOrNull()
            ?: return@withContext null
        val items = database.schemaQueries.selectItemsBySection(id.value).executeAsList()
        entity.toDomain(items)
    }

    override suspend fun save(section: TodoSection) {
        withContext(Dispatchers.Default) {
            database.transaction {
                database.schemaQueries.upsertSection(
                    id = section.id.value,
                    name = section.name,
                    startDate = section.dateRange?.start?.toString(),
                    endDate = section.dateRange?.endInclusive?.toString(),
                    type = section.type.name,
                    nextSectionId = section.nextSectionId?.value,
                    createdAt = section.createdAt.toString()
                )

                database.schemaQueries.deleteAllItemsBySection(section.id.value)

                section.items.forEachIndexed { index, item ->
                    database.schemaQueries.insertItem(
                        sectionId = section.id.value,
                        position = index.toLong(),
                        title = item.title,
                        isCompleted = if (item.isCompleted) 1L else 0L,
                        createdAt = item.createdAt.toString()
                    )
                }
            }
        }
    }

    override suspend fun delete(id: TodoSectionId) {
        withContext(Dispatchers.Default) {
            database.schemaQueries.deleteSectionById(id.value)
        }
    }

    override fun observeAll(): Flow<List<TodoSection>> {
        return database.schemaQueries.selectAllSections()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { entities ->
                entities.map { entity ->
                    val items = database.schemaQueries.selectItemsBySection(entity.id).executeAsList()
                    entity.toDomain(items)
                }
            }
    }

    override fun observeById(id: TodoSectionId): Flow<TodoSection?> {
        return database.schemaQueries.selectAllSections()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { entities ->
                val entity = entities.find { it.id == id.value } ?: return@map null
                val items = database.schemaQueries.selectItemsBySection(id.value).executeAsList()
                entity.toDomain(items)
            }
    }

    private fun TodoSectionEntity.toDomain(items: List<TodoItemEntity>): TodoSection {
        return TodoSection(
            id = TodoSectionId(this.id),
            name = this.name,
            dateRange = if (this.startDate != null && this.endDate != null) {
                DateRange(
                    start = LocalDate.parse(this.startDate),
                    endInclusive = LocalDate.parse(this.endDate)
                )
            } else null,
            type = TodoSectionType.valueOf(this.type),
            nextSectionId = this.nextSectionId?.let { TodoSectionId(it) },
            items = items.map { it.toDomain() },
            createdAt = Instant.parse(this.createdAt)
        )
    }

    private fun TodoItemEntity.toDomain(): TodoItem {
        return TodoItem(
            title = this.title,
            isCompleted = this.isCompleted == 1L,
            createdAt = Instant.parse(this.createdAt)
        )
    }
}
