package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import dev.panuszewski.endlesstodo.domain.TodoSectionType

class DeleteSectionUseCase(
    private val sectionRepository: TodoSectionRepository
) {
    /**
     * Deletes a CUSTOM section and all its items.
     * DATE_BASED sections cannot be deleted.
     * Also updates any anchor section that was pointing to this section.
     *
     * @return true if section was deleted, false if section doesn't exist or is DATE_BASED
     */
    suspend fun execute(sectionId: TodoSectionId): Boolean {
        val section = sectionRepository.getById(sectionId) ?: return false
        
        // Only CUSTOM sections can be deleted
        if (section.type == TodoSectionType.DATE_BASED) {
            return false
        }
        
        // Find any section that has nextSectionId pointing to this section (the anchor)
        // and clear its nextSectionId reference
        val allSections = sectionRepository.getAll()
        val anchorSection = allSections.find { it.nextSectionId == sectionId }
        if (anchorSection != null) {
            anchorSection.nextSectionId = null
            sectionRepository.save(anchorSection)
        }
        
        // Delete the section (this cascades to items via SQLDelight's ON DELETE CASCADE)
        sectionRepository.delete(sectionId)
        
        return true
    }
}
