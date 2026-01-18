package dev.panuszewski.endlesstodo.ui

import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionType

data class TodoSectionUiModel(
    val id: TodoSectionId,
    val displayName: String,
    val dateRange: DateRange?,
    val type: TodoSectionType,
    val items: List<TodoItemUiModel>,
    val canAddDayAfter: Boolean = false,
    val canRename: Boolean = false,
    val canDelete: Boolean = false
)

data class TodoItemUiModel(
    val index: Int,
    val title: String,
    val isCompleted: Boolean
)
