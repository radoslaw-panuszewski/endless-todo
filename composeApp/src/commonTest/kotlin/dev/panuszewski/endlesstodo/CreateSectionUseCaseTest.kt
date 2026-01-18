package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.application.CreateSectionUseCase
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import dev.panuszewski.endlesstodo.infrastructure.InMemoryTodoSectionRepository
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class CreateSectionUseCaseTest {

    @Test
    fun `creates DATE_BASED section with single day dateRange`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateSectionUseCase(repository) { null }
        val date = LocalDate(2026, 1, 20)
        val dateRange = DateRange.singleDay(date)

        // When
        val sectionId = useCase.execute(dateRange)

        // Then
        val section = repository.getById(sectionId)
        assertNotNull(section)
        assertEquals(TodoSectionType.DATE_BASED, section.type)
        assertEquals(dateRange, section.dateRange)
    }

    @Test
    fun `creates DATE_BASED section with weekend dateRange`() = runBlocking {
        // Given - January 24, 2026 is a Saturday
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateSectionUseCase(repository) { null }
        val saturday = LocalDate(2026, 1, 24)
        val dateRange = DateRange.weekend(saturday)

        // When
        val sectionId = useCase.execute(dateRange)

        // Then
        val section = repository.getById(sectionId)
        assertNotNull(section)
        assertEquals(TodoSectionType.DATE_BASED, section.type)
        assertEquals(dateRange, section.dateRange)
        assertEquals(saturday, section.dateRange?.start)
        assertEquals(LocalDate(2026, 1, 25), section.dateRange?.endInclusive)
    }

    @Test
    fun `created section has empty items list`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateSectionUseCase(repository) { null }
        val dateRange = DateRange.singleDay(LocalDate(2026, 1, 21))

        // When
        val sectionId = useCase.execute(dateRange)

        // Then
        val section = repository.getById(sectionId)
        assertNotNull(section)
        assertEquals(emptyList(), section.items)
    }

    @Test
    fun `created section has a generated name based on date`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateSectionUseCase(repository) { null }
        val date = LocalDate(2026, 1, 22)
        val dateRange = DateRange.singleDay(date)

        // When
        val sectionId = useCase.execute(dateRange)

        // Then
        val section = repository.getById(sectionId)
        assertNotNull(section)
        // Name is stored but display name is computed by DateLabelService
        assertEquals("January 22, 2026", section.name)
    }

    @Test
    fun `created weekend section has Weekend as name`() = runBlocking {
        // Given - January 24, 2026 is a Saturday
        val repository = InMemoryTodoSectionRepository()
        val useCase = CreateSectionUseCase(repository) { null }
        val saturday = LocalDate(2026, 1, 24)
        val dateRange = DateRange.weekend(saturday)

        // When
        val sectionId = useCase.execute(dateRange)

        // Then
        val section = repository.getById(sectionId)
        assertNotNull(section)
        assertEquals("Weekend", section.name)
    }
}
