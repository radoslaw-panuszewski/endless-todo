package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import dev.panuszewski.endlesstodo.domain.TodoSectionType

/**
 * Moves a CUSTOM section to be positioned immediately after a new anchor section.
 * 
 * The linked list is maintained through nextSectionId on anchor sections:
 * - Anchor.nextSectionId -> CustomSection (custom appears after anchor)
 * 
 * When moving CustomA to after NewAnchor:
 * 1. Find old anchor pointing to CustomA and update to bypass it
 * 2. CustomA takes over NewAnchor's nextSectionId (if any)
 * 3. NewAnchor's nextSectionId is set to CustomA
 * 
 * Only CUSTOM sections can be moved. DATE_BASED sections are fixed by chronological order.
 */
class MoveSectionUseCase(
    private val sectionRepository: TodoSectionRepository
) {
    /**
     * @param sectionToMoveId The ID of the CUSTOM section to move
     * @param newAnchorId The ID of the section after which to place the moved section
     * @return true if move succeeded, false if validation failed or sections don't exist
     */
    suspend fun execute(sectionToMoveId: TodoSectionId, newAnchorId: TodoSectionId): Boolean {
        // Cannot move section after itself
        if (sectionToMoveId == newAnchorId) {
            return false
        }
        
        val sectionToMove = sectionRepository.getById(sectionToMoveId) ?: return false
        val newAnchor = sectionRepository.getById(newAnchorId) ?: return false
        
        // Only CUSTOM sections can be moved
        if (sectionToMove.type == TodoSectionType.DATE_BASED) {
            return false
        }
        
        // Check if already in position (newAnchor already points to sectionToMove)
        if (newAnchor.nextSectionId == sectionToMoveId) {
            return true // No-op, but successful
        }
        
        val allSections = sectionRepository.getAll()
        
        // Step 1: Find old anchor that currently points to sectionToMove and unlink
        val oldAnchor = allSections.find { it.nextSectionId == sectionToMoveId }
        if (oldAnchor != null) {
            // Old anchor should now point to what sectionToMove was pointing to (bypass)
            oldAnchor.nextSectionId = sectionToMove.nextSectionId
            sectionRepository.save(oldAnchor)
        }
        
        // Step 2: sectionToMove takes over newAnchor's nextSectionId
        sectionToMove.nextSectionId = newAnchor.nextSectionId
        sectionRepository.save(sectionToMove)
        
        // Step 3: newAnchor now points to sectionToMove
        newAnchor.nextSectionId = sectionToMoveId
        sectionRepository.save(newAnchor)
        
        return true
    }
}
