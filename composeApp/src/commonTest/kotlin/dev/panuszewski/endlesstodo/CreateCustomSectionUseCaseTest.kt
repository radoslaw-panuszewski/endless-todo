package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.application.CreateCustomSectionUseCase
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import dev.panuszewski.endlesstodo.infrastructure.InMemoryTodoSectionRepository
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CreateCustomSectionUseCaseTest {

    @Test
    fun `creates CUSTOM section with name and null dateRange`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateCustomSectionUseCase(repository) { null }
        val name = "In my free time"

        // When
        val sectionId = useCase.execute(name, afterSectionId = null)

        // Then
        assertNotNull(sectionId)
        val section = repository.getById(sectionId)
        assertNotNull(section)
        assertEquals(TodoSectionType.CUSTOM, section.type)
        assertEquals(name, section.name)
        assertNull(section.dateRange)
    }

    @Test
    fun `created custom section has empty items list`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateCustomSectionUseCase(repository) { null }

        // When
        val sectionId = useCase.execute("My Section", afterSectionId = null)

        // Then
        assertNotNull(sectionId)
        val section = repository.getById(sectionId)
        assertNotNull(section)
        assertEquals(emptyList(), section.items)
    }

    @Test
    fun `custom section is positioned after anchor section`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateCustomSectionUseCase(repository) { null }
        
        // Create an existing "Today" section as anchor
        val todaySection = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        repository.save(todaySection)

        // When
        val customSectionId = useCase.execute("In my free time", afterSectionId = todaySection.id)

        // Then
        // Verify the anchor section now points to the new custom section
        val updatedAnchorSection = repository.getById(todaySection.id)
        assertNotNull(updatedAnchorSection)
        assertEquals(customSectionId, updatedAnchorSection.nextSectionId)
    }

    @Test
    fun `custom section preserves chain when inserted between sections`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateCustomSectionUseCase(repository) { null }
        
        // Create chain: Today -> Tomorrow
        val todaySection = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        val tomorrowSection = TodoSection.dateBased(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 19))
        )
        todaySection.nextSectionId = tomorrowSection.id
        repository.save(todaySection)
        repository.save(tomorrowSection)

        // When - insert custom section after Today
        val customSectionId = useCase.execute("My Custom", afterSectionId = todaySection.id)

        // Then - chain should be: Today -> Custom -> Tomorrow
        assertNotNull(customSectionId)
        val updatedToday = repository.getById(todaySection.id)
        val customSection = repository.getById(customSectionId)
        
        assertNotNull(updatedToday)
        assertNotNull(customSection)
        assertEquals(customSectionId, updatedToday.nextSectionId)
        assertEquals(tomorrowSection.id, customSection.nextSectionId)
    }

    @Test
    fun `returns null when name is empty`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateCustomSectionUseCase(repository) { null }

        // When
        val result = useCase.execute("", afterSectionId = null)

        // Then
        assertNull(result)
        assertEquals(0, repository.getAll().size)
    }

    @Test
    fun `returns null when name is blank`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateCustomSectionUseCase(repository) { null }

        // When
        val result = useCase.execute("   ", afterSectionId = null)

        // Then
        assertNull(result)
        assertEquals(0, repository.getAll().size)
    }
}
