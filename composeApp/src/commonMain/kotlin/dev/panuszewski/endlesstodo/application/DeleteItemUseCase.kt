package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository

/**
 * Deletes an item from a section by its index.
 */
class DeleteItemUseCase(
    private val sectionRepository: TodoSectionRepository
) {
    suspend fun execute(sectionId: TodoSectionId, itemIndex: Int): Boolean {
        val section = sectionRepository.getById(sectionId) ?: return false
        
        if (itemIndex !in section.items.indices) {
            return false
        }
        
        section.removeItem(itemIndex)
        sectionRepository.save(section)
        return true
    }
}
