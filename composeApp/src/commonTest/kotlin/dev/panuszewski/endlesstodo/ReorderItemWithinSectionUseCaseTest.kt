package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.application.ReorderItemWithinSectionUseCase
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.infrastructure.InMemoryTodoSectionRepository
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReorderItemWithinSectionUseCaseTest {
    
    // T104: moves incomplete item to new position
    @Test
    fun `moves incomplete item to new position`() = runBlocking {
        // Given: Section with 3 incomplete items: A, B, C
        val repository = InMemoryTodoSectionRepository()
        val useCase = ReorderItemWithinSectionUseCase(repository)
        
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        section.addItem("C") // index 0 after all adds
        section.addItem("B") // index 0 after all adds
        section.addItem("A") // index 0 after all adds
        // Order after adds: A(0), B(1), C(2)
        
        repository.save(section)
        
        // When: Move A (index 0) to index 2
        val result = useCase.execute(section.id, fromIndex = 0, toIndex = 2)
        
        // Then
        assertTrue(result)
        val updated = repository.getById(section.id)!!
        assertEquals("B", updated.items[0].title)
        assertEquals("C", updated.items[1].title)
        assertEquals("A", updated.items[2].title)
    }
    
    @Test
    fun `moves item up in list`() = runBlocking {
        // Given: Section with 3 incomplete items: A, B, C
        val repository = InMemoryTodoSectionRepository()
        val useCase = ReorderItemWithinSectionUseCase(repository)
        
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        section.addItem("C")
        section.addItem("B")
        section.addItem("A")
        // Order: A(0), B(1), C(2)
        
        repository.save(section)
        
        // When: Move C (index 2) to index 0
        val result = useCase.execute(section.id, fromIndex = 2, toIndex = 0)
        
        // Then
        assertTrue(result)
        val updated = repository.getById(section.id)!!
        assertEquals("C", updated.items[0].title)
        assertEquals("A", updated.items[1].title)
        assertEquals("B", updated.items[2].title)
    }
    
    // T105: rejects reordering completed items
    @Test
    fun `rejects reordering completed items`() = runBlocking {
        // Given: Section with 1 incomplete and 1 completed item
        val repository = InMemoryTodoSectionRepository()
        val useCase = ReorderItemWithinSectionUseCase(repository)
        
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        section.addItem("Incomplete")
        section.addItem("Completed")
        section.completeItem(0) // Complete the first one, now at end
        // Order: Incomplete(0), Completed(1)
        
        repository.save(section)
        
        // When: Try to move completed item
        val result = useCase.execute(section.id, fromIndex = 1, toIndex = 0)
        
        // Then
        assertFalse(result)
        // Order should be unchanged
        val updated = repository.getById(section.id)!!
        assertEquals("Incomplete", updated.items[0].title)
        assertEquals("Completed", updated.items[1].title)
    }
    
    // T106: rejects moving incomplete item into completed items area
    @Test
    fun `rejects moving incomplete item into completed items area`() = runBlocking {
        // Given: Section with 2 incomplete and 1 completed
        val repository = InMemoryTodoSectionRepository()
        val useCase = ReorderItemWithinSectionUseCase(repository)
        
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        section.addItem("Complete Me")
        section.addItem("B")
        section.addItem("A")
        section.completeItem(0) // Complete "A", moves to end
        // Order: B(0), Complete Me(1), A-completed(2)
        
        repository.save(section)
        
        // When: Try to move B to index 2 (completed area)
        val result = useCase.execute(section.id, fromIndex = 0, toIndex = 2)
        
        // Then: Should fail - can't move into completed area
        assertFalse(result)
    }
    
    @Test
    fun `returns false for non-existent section`() = runBlocking {
        val repository = InMemoryTodoSectionRepository()
        val useCase = ReorderItemWithinSectionUseCase(repository)
        
        val result = useCase.execute(TodoSectionId(), fromIndex = 0, toIndex = 1)
        
        assertFalse(result)
    }
    
    @Test
    fun `returns false for invalid from index`() = runBlocking {
        val repository = InMemoryTodoSectionRepository()
        val useCase = ReorderItemWithinSectionUseCase(repository)
        
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        section.addItem("A")
        repository.save(section)
        
        val result = useCase.execute(section.id, fromIndex = 5, toIndex = 0)
        
        assertFalse(result)
    }
    
    @Test
    fun `returns false for invalid to index`() = runBlocking {
        val repository = InMemoryTodoSectionRepository()
        val useCase = ReorderItemWithinSectionUseCase(repository)
        
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        section.addItem("A")
        repository.save(section)
        
        val result = useCase.execute(section.id, fromIndex = 0, toIndex = 5)
        
        assertFalse(result)
    }
    
    @Test
    fun `no-op when from equals to`() = runBlocking {
        val repository = InMemoryTodoSectionRepository()
        val useCase = ReorderItemWithinSectionUseCase(repository)
        
        val section = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 18))
        )
        section.addItem("A")
        repository.save(section)
        
        val result = useCase.execute(section.id, fromIndex = 0, toIndex = 0)
        
        assertTrue(result) // Success, but no change
        val updated = repository.getById(section.id)!!
        assertEquals("A", updated.items[0].title)
    }
}
