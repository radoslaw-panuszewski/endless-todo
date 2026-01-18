package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.db.AppDatabase
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import dev.panuszewski.endlesstodo.infrastructure.SqlDelightTodoSectionRepository
import dev.panuszewski.endlesstodo.infrastructure.createDatabase

class AppDependencies(
    private val database: AppDatabase = createDatabase()
) {
    val sectionRepository: TodoSectionRepository by lazy {
        SqlDelightTodoSectionRepository(database)
    }
}
