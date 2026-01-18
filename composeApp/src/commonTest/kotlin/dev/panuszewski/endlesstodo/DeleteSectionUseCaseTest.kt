package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.application.DeleteSectionUseCase
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.infrastructure.InMemoryTodoSectionRepository
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DeleteSectionUseCaseTest {

    @Test
    fun `deletes CUSTOM section successfully`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = DeleteSectionUseCase(repository)
        val section = TodoSection.custom(name = "Custom Section")
        repository.save(section)

        // When
        val result = useCase.execute(section.id)

        // Then
        assertTrue(result)
        assertNull(repository.getById(section.id))
    }

    @Test
    fun `deletes CUSTOM section with items (cascade)`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = DeleteSectionUseCase(repository)
        val section = TodoSection.custom(name = "Custom Section")
        section.addItem("Task 1")
        section.addItem("Task 2")
        section.addItem("Task 3")
        repository.save(section)
        
        assertEquals(3, repository.getById(section.id)?.items?.size)

        // When
        val result = useCase.execute(section.id)

        // Then
        assertTrue(result)
        assertNull(repository.getById(section.id))
    }

    @Test
    fun `rejects deleting DATE_BASED section`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = DeleteSectionUseCase(repository)
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        repository.save(section)

        // When
        val result = useCase.execute(section.id)

        // Then
        assertFalse(result)
        // Section should still exist
        assertEquals(section.id, repository.getById(section.id)?.id)
    }

    @Test
    fun `returns false when section does not exist`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = DeleteSectionUseCase(repository)

        // When
        val result = useCase.execute(TodoSectionId())

        // Then
        assertFalse(result)
    }

    @Test
    fun `updates anchor section nextSectionId when deleting linked custom section`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = DeleteSectionUseCase(repository)
        
        // Create anchor section that points to custom section
        val customSection = TodoSection.custom(name = "Custom Section")
        val anchorSection = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        // Anchor's nextSectionId points to the custom section
        anchorSection.nextSectionId = customSection.id
        
        repository.save(anchorSection)
        repository.save(customSection)

        // When
        val result = useCase.execute(customSection.id)

        // Then
        assertTrue(result)
        assertNull(repository.getById(customSection.id))
        // Anchor should have its nextSectionId cleared
        val updatedAnchor = repository.getById(anchorSection.id)
        assertNull(updatedAnchor?.nextSectionId)
    }
}
