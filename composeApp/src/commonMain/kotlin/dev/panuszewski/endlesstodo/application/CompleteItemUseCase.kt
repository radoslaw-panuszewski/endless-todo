package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository

class CompleteItemUseCase(
    private val repository: TodoSectionRepository
) {
    suspend fun execute(sectionId: TodoSectionId, itemIndex: Int, complete: Boolean) {
        val section = repository.getById(sectionId) ?: return
        if (complete) {
            section.completeItem(itemIndex)
        } else {
            section.uncompleteItem(itemIndex)
        }
        repository.save(section)
    }
}
