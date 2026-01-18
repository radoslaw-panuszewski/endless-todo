package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository

/**
 * Reorders an incomplete item within a section.
 * 
 * Rules:
 * - Only incomplete items can be reordered
 * - Items cannot be moved into the completed items area
 * - Completed items always stay at the bottom
 */
class ReorderItemWithinSectionUseCase(
    private val sectionRepository: TodoSectionRepository
) {
    suspend fun execute(sectionId: TodoSectionId, fromIndex: Int, toIndex: Int): Boolean {
        val section = sectionRepository.getById(sectionId) ?: return false
        
        // Validate indices
        if (fromIndex !in section.items.indices || toIndex !in section.items.indices) {
            return false
        }
        
        // No-op if same position
        if (fromIndex == toIndex) {
            return true
        }
        
        val item = section.items.getOrNull(fromIndex) ?: return false
        
        // Cannot reorder completed items
        if (item.isCompleted) {
            return false
        }
        
        // Cannot move into completed area
        val firstCompletedIndex = section.items.indexOfFirst { it.isCompleted }
        if (firstCompletedIndex != -1 && toIndex >= firstCompletedIndex) {
            return false
        }
        
        section.reorderItem(fromIndex, toIndex)
        sectionRepository.save(section)
        return true
    }
}
