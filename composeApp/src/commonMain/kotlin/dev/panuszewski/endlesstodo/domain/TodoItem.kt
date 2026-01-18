package dev.panuszewski.endlesstodo.domain

import kotlin.time.Clock
import kotlin.time.Instant

data class TodoItem(
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Instant = Clock.System.now()
) {
    init {
        require(title.isNotBlank()) { "Title cannot be blank" }
    }

    fun complete(): TodoItem = copy(isCompleted = true)

    fun uncomplete(): TodoItem = copy(isCompleted = false)

    fun rename(newTitle: String): TodoItem {
        require(newTitle.isNotBlank()) { "Title cannot be blank" }
        return copy(title = newTitle)
    }
}
