package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository

class AddItemToSectionUseCase(
    private val repository: TodoSectionRepository
) {
    suspend fun execute(sectionId: TodoSectionId, title: String) {
        val section = repository.getById(sectionId) ?: return
        section.addItem(title)
        repository.save(section)
    }
}
