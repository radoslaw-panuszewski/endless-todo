package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoItem
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository

/**
 * Moves an item from one section to another.
 * The item is removed from the source section and added to the destination section.
 */
class MoveItemBetweenSectionsUseCase(
    private val sectionRepository: TodoSectionRepository
) {
    /**
     * @param fromSectionId The section to move the item from
     * @param itemIndex The index of the item in the source section
     * @param toSectionId The section to move the item to
     * @return true if successful, false if validation failed or sections don't exist
     */
    suspend fun execute(fromSectionId: TodoSectionId, itemIndex: Int, toSectionId: TodoSectionId): Boolean {
        // Can't move to same section
        if (fromSectionId == toSectionId) {
            return false
        }
        
        val fromSection = sectionRepository.getById(fromSectionId) ?: return false
        val toSection = sectionRepository.getById(toSectionId) ?: return false
        
        // Validate index
        if (itemIndex !in fromSection.items.indices) {
            return false
        }
        
        val item = fromSection.items[itemIndex]
        
        // Remove from source
        fromSection.removeItem(itemIndex)
        
        // Add to destination (at top for incomplete, keeps completion state)
        if (item.isCompleted) {
            // For completed items, add at end (they stay completed)
            toSection.addItem(item.title)
            // Complete the newly added item
            toSection.completeItem(0)
        } else {
            // For incomplete items, add at top
            toSection.addItem(item.title)
        }
        
        sectionRepository.save(fromSection)
        sectionRepository.save(toSection)
        return true
    }
}
