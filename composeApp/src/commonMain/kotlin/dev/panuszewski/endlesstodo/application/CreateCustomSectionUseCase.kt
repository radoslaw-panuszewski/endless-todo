package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import kotlin.time.Clock
import kotlin.time.Instant

class CreateCustomSectionUseCase(
    private val repository: TodoSectionRepository,
    private val clock: () -> Instant? = { Clock.System.now() }
) {
    /**
     * Creates a new custom section with the given name.
     * 
     * @param name The name for the custom section
     * @param afterSectionId Optional section ID to place the new section after.
     *                       If provided, the new section will be inserted into the linked list
     *                       right after the specified section.
     * @return The ID of the created section, or null if the name is blank
     */
    suspend fun execute(name: String, afterSectionId: TodoSectionId?): TodoSectionId? {
        if (name.isBlank()) {
            return null
        }
        
        val section = TodoSection.custom(
            name = name,
            createdAt = clock()
        )
        
        // If we have an anchor section, insert the new section after it
        if (afterSectionId != null) {
            val anchorSection = repository.getById(afterSectionId)
            if (anchorSection != null) {
                // New section points to whatever the anchor was pointing to
                section.nextSectionId = anchorSection.nextSectionId
                // Anchor now points to the new section
                anchorSection.nextSectionId = section.id
                repository.save(anchorSection)
            }
        }
        
        repository.save(section)
        return section.id
    }
}
