package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.application.GetAllSectionsUseCase
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.infrastructure.InMemoryTodoSectionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetAllSectionsUseCaseTest {
    
    // T098: filters out empty DATE_BASED sections
    @Test
    fun `filters out empty DATE_BASED sections`() = runBlocking {
        // Given: an empty DATE_BASED section for tomorrow
        val repository = InMemoryTodoSectionRepository()
        val useCase = GetAllSectionsUseCase(repository)
        
        val today = LocalDate(2026, 1, 18)
        val tomorrow = LocalDate(2026, 1, 19)
        val emptyTomorrowSection = TodoSection.dateBased(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(tomorrow)
        )
        repository.save(emptyTomorrowSection)
        
        // When: getting all sections
        val result = useCase.execute(today = today).first()
        
        // Then: the empty section should be filtered out
        assertTrue(result.isEmpty(), "Empty DATE_BASED sections should be filtered out")
    }
    
    @Test
    fun `keeps DATE_BASED sections that have items`() = runBlocking {
        // Given: a DATE_BASED section with items
        val repository = InMemoryTodoSectionRepository()
        val useCase = GetAllSectionsUseCase(repository)
        
        val today = LocalDate(2026, 1, 18)
        val tomorrow = LocalDate(2026, 1, 19)
        val sectionWithItems = TodoSection.dateBased(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(tomorrow)
        )
        sectionWithItems.addItem("Buy groceries")
        repository.save(sectionWithItems)
        
        // When: getting all sections
        val result = useCase.execute(today = today).first()
        
        // Then: the section should be included
        assertEquals(1, result.size)
        assertEquals(sectionWithItems.id, result[0].section.id)
    }
    
    @Test
    fun `keeps CUSTOM sections even if empty`() = runBlocking {
        // Given: an empty CUSTOM section
        val repository = InMemoryTodoSectionRepository()
        val useCase = GetAllSectionsUseCase(repository)
        
        val today = LocalDate(2026, 1, 18)
        val customSection = TodoSection.custom(name = "In my free time")
        repository.save(customSection)
        
        // When: getting all sections
        val result = useCase.execute(today = today).first()
        
        // Then: the custom section should still be included (only DATE_BASED are filtered)
        assertEquals(1, result.size)
        assertEquals(customSection.id, result[0].section.id)
    }
    
    // T099: keeps "Today" section even if empty on first launch
    @Test
    fun `keeps Today section even if empty`() = runBlocking {
        // Given: an empty "Today" section (the section containing today's date)
        val repository = InMemoryTodoSectionRepository()
        val useCase = GetAllSectionsUseCase(repository)
        
        val today = LocalDate(2026, 1, 18)
        val todaySection = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        repository.save(todaySection)
        
        // When: getting all sections with today = 2026-01-18
        val result = useCase.execute(today = today).first()
        
        // Then: the Today section should be kept even if empty
        assertEquals(1, result.size)
        assertEquals(todaySection.id, result[0].section.id)
    }
    
    @Test
    fun `filters empty past DATE_BASED sections`() = runBlocking {
        // Given: an empty DATE_BASED section for yesterday
        val repository = InMemoryTodoSectionRepository()
        val useCase = GetAllSectionsUseCase(repository)
        
        val today = LocalDate(2026, 1, 18)
        val yesterday = LocalDate(2026, 1, 17)
        val emptyYesterdaySection = TodoSection.dateBased(
            name = "Yesterday",
            dateRange = DateRange.singleDay(yesterday)
        )
        repository.save(emptyYesterdaySection)
        
        // When: getting all sections
        val result = useCase.execute(today = today).first()
        
        // Then: empty past sections should be filtered out
        assertTrue(result.isEmpty(), "Empty past DATE_BASED sections should be filtered out")
    }
    
    @Test
    fun `mixed scenario - keeps non-empty and filters empty DATE_BASED`() = runBlocking {
        // Given: mix of empty and non-empty sections
        val repository = InMemoryTodoSectionRepository()
        val useCase = GetAllSectionsUseCase(repository)
        
        val today = LocalDate(2026, 1, 18)
        val tomorrow = LocalDate(2026, 1, 19)
        val dayAfter = LocalDate(2026, 1, 20)
        
        val todaySection = TodoSection.dateBased(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        // Today is empty but should be kept
        
        val tomorrowSection = TodoSection.dateBased(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(tomorrow)
        )
        tomorrowSection.addItem("Task for tomorrow")
        
        val dayAfterSection = TodoSection.dateBased(
            name = "Day After",
            dateRange = DateRange.singleDay(dayAfter)
        )
        // Day after is empty and should be filtered
        
        val customSection = TodoSection.custom(name = "Someday")
        // Custom is empty but should be kept
        
        repository.save(todaySection)
        repository.save(tomorrowSection)
        repository.save(dayAfterSection)
        repository.save(customSection)
        
        // When: getting all sections
        val result = useCase.execute(today = today).first()
        
        // Then: should have Today (empty but today), Tomorrow (has items), Custom (always kept)
        assertEquals(3, result.size)
        val ids = result.map { it.section.id }
        assertTrue(todaySection.id in ids, "Today should be kept even if empty")
        assertTrue(tomorrowSection.id in ids, "Tomorrow should be kept (has items)")
        assertTrue(customSection.id in ids, "Custom should be kept even if empty")
        assertTrue(dayAfterSection.id !in ids, "Empty day-after should be filtered out")
    }
}
