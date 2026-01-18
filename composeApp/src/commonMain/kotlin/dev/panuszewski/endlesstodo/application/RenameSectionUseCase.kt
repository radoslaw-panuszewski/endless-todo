package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import dev.panuszewski.endlesstodo.domain.TodoSectionType

class RenameSectionUseCase(
    private val repository: TodoSectionRepository
) {
    /**
     * Renames a CUSTOM section. DATE_BASED sections cannot be renamed.
     * 
     * @param sectionId The ID of the section to rename
     * @param newName The new name for the section (will be trimmed)
     * @return true if the rename was successful, false if:
     *         - The section doesn't exist
     *         - The section is DATE_BASED
     *         - The new name is blank
     */
    suspend fun execute(sectionId: TodoSectionId, newName: String): Boolean {
        val trimmedName = newName.trim()
        if (trimmedName.isBlank()) {
            return false
        }
        
        val section = repository.getById(sectionId) ?: return false
        
        // Only CUSTOM sections can be renamed
        if (section.type != TodoSectionType.CUSTOM) {
            return false
        }
        
        section.rename(trimmedName)
        repository.save(section)
        return true
    }
}
