package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.application.MoveSectionUseCase
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import dev.panuszewski.endlesstodo.infrastructure.InMemoryTodoSectionRepository
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MoveSectionUseCaseTest {

    @Test
    fun `moves CUSTOM section to new anchor successfully`() = runBlocking {
        // Given: Today -> CustomA (custom section after Today)
        //        Tomorrow (no custom section after)
        // We want to move CustomA to be after Tomorrow instead
        val repository = InMemoryTodoSectionRepository()
        val useCase = MoveSectionUseCase(repository)
        
        val today = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        val customA = TodoSection.custom(name = "Custom A")
        val tomorrow = TodoSection.dateBased(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 19))
        )
        
        // Link: Today -> CustomA
        today.nextSectionId = customA.id
        
        repository.save(today)
        repository.save(customA)
        repository.save(tomorrow)
        
        // When: Move CustomA to be after Tomorrow
        val result = useCase.execute(customA.id, tomorrow.id)
        
        // Then
        assertTrue(result)
        
        // Today should no longer point to CustomA
        val updatedToday = repository.getById(today.id)
        assertNull(updatedToday?.nextSectionId)
        
        // Tomorrow should now point to CustomA
        val updatedTomorrow = repository.getById(tomorrow.id)
        assertEquals(customA.id, updatedTomorrow?.nextSectionId)
        
        // CustomA should have no next (was end of chain, still end of chain)
        val updatedCustomA = repository.getById(customA.id)
        assertNull(updatedCustomA?.nextSectionId)
    }

    @Test
    fun `moves CUSTOM section and preserves chain`() = runBlocking {
        // Given: Today -> CustomA -> CustomB
        //        Tomorrow (no custom)
        // Move CustomA to after Tomorrow
        // Expected: Today -> CustomB, Tomorrow -> CustomA
        val repository = InMemoryTodoSectionRepository()
        val useCase = MoveSectionUseCase(repository)
        
        val today = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        val customA = TodoSection.custom(name = "Custom A")
        val customB = TodoSection.custom(name = "Custom B")
        val tomorrow = TodoSection.dateBased(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 19))
        )
        
        // Chain: Today -> CustomA -> CustomB
        today.nextSectionId = customA.id
        customA.nextSectionId = customB.id
        
        repository.save(today)
        repository.save(customA)
        repository.save(customB)
        repository.save(tomorrow)
        
        // When: Move CustomA to be after Tomorrow
        val result = useCase.execute(customA.id, tomorrow.id)
        
        // Then
        assertTrue(result)
        
        // Today should now point to CustomB (bypass CustomA)
        val updatedToday = repository.getById(today.id)
        assertEquals(customB.id, updatedToday?.nextSectionId)
        
        // Tomorrow should now point to CustomA
        val updatedTomorrow = repository.getById(tomorrow.id)
        assertEquals(customA.id, updatedTomorrow?.nextSectionId)
        
        // CustomA should have no next (end of new chain)
        val updatedCustomA = repository.getById(customA.id)
        assertNull(updatedCustomA?.nextSectionId)
    }

    @Test
    fun `moves CUSTOM section into existing chain at anchor`() = runBlocking {
        // Given: Today (no custom)
        //        Tomorrow -> CustomB
        // Move CustomA (orphan) to after Tomorrow
        // Expected: Tomorrow -> CustomA -> CustomB
        val repository = InMemoryTodoSectionRepository()
        val useCase = MoveSectionUseCase(repository)
        
        val today = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        val customA = TodoSection.custom(name = "Custom A")
        val customB = TodoSection.custom(name = "Custom B")
        val tomorrow = TodoSection.dateBased(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 19))
        )
        
        // Chain: Tomorrow -> CustomB
        tomorrow.nextSectionId = customB.id
        
        repository.save(today)
        repository.save(customA)
        repository.save(customB)
        repository.save(tomorrow)
        
        // When: Move CustomA to be after Tomorrow
        val result = useCase.execute(customA.id, tomorrow.id)
        
        // Then
        assertTrue(result)
        
        // Tomorrow should now point to CustomA
        val updatedTomorrow = repository.getById(tomorrow.id)
        assertEquals(customA.id, updatedTomorrow?.nextSectionId)
        
        // CustomA should now point to CustomB
        val updatedCustomA = repository.getById(customA.id)
        assertEquals(customB.id, updatedCustomA?.nextSectionId)
    }

    @Test
    fun `rejects moving DATE_BASED section`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = MoveSectionUseCase(repository)
        
        val today = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        val tomorrow = TodoSection.dateBased(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 19))
        )
        
        repository.save(today)
        repository.save(tomorrow)
        
        // When: Try to move Today (DATE_BASED) to after Tomorrow
        val result = useCase.execute(today.id, tomorrow.id)
        
        // Then
        assertFalse(result)
        
        // Nothing should have changed
        val unchangedTomorrow = repository.getById(tomorrow.id)
        assertNull(unchangedTomorrow?.nextSectionId)
    }

    @Test
    fun `returns false when section to move does not exist`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = MoveSectionUseCase(repository)
        
        val today = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        repository.save(today)
        
        // When
        val result = useCase.execute(TodoSectionId(), today.id)
        
        // Then
        assertFalse(result)
    }

    @Test
    fun `returns false when anchor section does not exist`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = MoveSectionUseCase(repository)
        
        val customA = TodoSection.custom(name = "Custom A")
        repository.save(customA)
        
        // When
        val result = useCase.execute(customA.id, TodoSectionId())
        
        // Then
        assertFalse(result)
    }

    @Test
    fun `returns false when moving section to itself`() = runBlocking {
        // Given
        val repository = InMemoryTodoSectionRepository()
        val useCase = MoveSectionUseCase(repository)
        
        val customA = TodoSection.custom(name = "Custom A")
        repository.save(customA)
        
        // When: Try to move CustomA after CustomA
        val result = useCase.execute(customA.id, customA.id)
        
        // Then
        assertFalse(result)
    }

    @Test
    fun `no-op when section is already in position`() = runBlocking {
        // Given: Today -> CustomA (already in place)
        val repository = InMemoryTodoSectionRepository()
        val useCase = MoveSectionUseCase(repository)
        
        val today = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        val customA = TodoSection.custom(name = "Custom A")
        
        today.nextSectionId = customA.id
        
        repository.save(today)
        repository.save(customA)
        
        // When: Move CustomA to after Today (same position)
        val result = useCase.execute(customA.id, today.id)
        
        // Then: Should succeed but be a no-op
        assertTrue(result)
        
        val updatedToday = repository.getById(today.id)
        assertEquals(customA.id, updatedToday?.nextSectionId)
    }
}
