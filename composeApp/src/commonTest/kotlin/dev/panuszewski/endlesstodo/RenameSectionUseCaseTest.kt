package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.application.RenameSectionUseCase
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import dev.panuszewski.endlesstodo.infrastructure.InMemoryTodoSectionRepository
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RenameSectionUseCaseTest {

    @Test
    fun `renames CUSTOM section successfully`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = RenameSectionUseCase(repository)
        val section = TodoSection.custom(name = "Old Name")
        repository.save(section)

        // When
        val result = useCase.execute(section.id, "New Name")

        // Then
        assertTrue(result)
        val updatedSection = repository.getById(section.id)
        assertNotNull(updatedSection)
        assertEquals("New Name", updatedSection.name)
    }

    @Test
    fun `rejects renaming DATE_BASED section`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = RenameSectionUseCase(repository)
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        repository.save(section)

        // When
        val result = useCase.execute(section.id, "New Name")

        // Then
        assertFalse(result)
        val unchangedSection = repository.getById(section.id)
        assertNotNull(unchangedSection)
        assertEquals("Today", unchangedSection.name)
    }

    @Test
    fun `rejects renaming with empty name`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = RenameSectionUseCase(repository)
        val section = TodoSection.custom(name = "Original Name")
        repository.save(section)

        // When
        val result = useCase.execute(section.id, "")

        // Then
        assertFalse(result)
        val unchangedSection = repository.getById(section.id)
        assertNotNull(unchangedSection)
        assertEquals("Original Name", unchangedSection.name)
    }

    @Test
    fun `rejects renaming with blank name`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = RenameSectionUseCase(repository)
        val section = TodoSection.custom(name = "Original Name")
        repository.save(section)

        // When
        val result = useCase.execute(section.id, "   ")

        // Then
        assertFalse(result)
        val unchangedSection = repository.getById(section.id)
        assertNotNull(unchangedSection)
        assertEquals("Original Name", unchangedSection.name)
    }

    @Test
    fun `returns false when section does not exist`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = RenameSectionUseCase(repository)

        // When
        val result = useCase.execute(dev.panuszewski.endlesstodo.domain.TodoSectionId(), "New Name")

        // Then
        assertFalse(result)
    }

    @Test
    fun `trims whitespace from new name`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = RenameSectionUseCase(repository)
        val section = TodoSection.custom(name = "Old Name")
        repository.save(section)

        // When
        val result = useCase.execute(section.id, "  New Name  ")

        // Then
        assertTrue(result)
        val updatedSection = repository.getById(section.id)
        assertNotNull(updatedSection)
        assertEquals("New Name", updatedSection.name)
    }
}
