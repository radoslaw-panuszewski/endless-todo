package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

sealed class DaySuggestion {
    abstract val label: String
    
    data class DateBased(
        override val label: String,
        val dateRange: DateRange
    ) : DaySuggestion()
    
    data object Custom : DaySuggestion() {
        override val label: String = "Custom"
    }
}

class DaySuggestionService {

    companion object {
        private const val MAX_SUGGESTIONS = 7
    }

    fun getSuggestions(
        anchorSection: TodoSection,
        existingSections: List<TodoSection>,
        today: LocalDate,
        nextSection: TodoSection? = null
    ): List<DaySuggestion> {
        val daySuggestions = mutableListOf<DaySuggestion>()
        
        // Start from the day after the anchor section ends
        val anchorEnd = anchorSection.dateRange?.endInclusive
        
        // Only DATE_BASED sections can have day suggestions
        if (anchorEnd != null) {
            val startDate = anchorEnd.plus(1, DateTimeUnit.DAY)
            
            // Determine the end date (exclusive) - either the start of the next section or unlimited
            val endDateExclusive = nextSection?.dateRange?.start
            
            // If anchor and next section are NOT consecutive, there's a gap for day suggestions
            if (endDateExclusive == null || startDate < endDateExclusive) {
                // Get all dates that are already covered by existing sections
                val coveredDates = existingSections
                    .filter { it.type == TodoSectionType.DATE_BASED }
                    .flatMap { section ->
                        val range = section.dateRange ?: return@flatMap emptyList()
                        generateDateSequence(range.start, range.endInclusive)
                    }
                    .toSet()
                
                var currentDate = startDate
                var count = 0
                
                while (count < MAX_SUGGESTIONS) {
                    // Stop if we've reached the next section's start date
                    if (endDateExclusive != null && currentDate >= endDateExclusive) {
                        break
                    }
                    
                    // Skip dates that are already covered
                    if (currentDate in coveredDates) {
                        currentDate = currentDate.plus(1, DateTimeUnit.DAY)
                        continue
                    }
                    
                    // Check for weekend suggestion (Saturday)
                    if (currentDate.dayOfWeek == DayOfWeek.SATURDAY) {
                        val sunday = currentDate.plus(1, DateTimeUnit.DAY)
                        // Only add weekend if both Saturday and Sunday are available
                        if (sunday !in coveredDates && 
                            (endDateExclusive == null || sunday < endDateExclusive)) {
                            daySuggestions.add(DaySuggestion.DateBased(
                                label = "Weekend",
                                dateRange = DateRange.weekend(currentDate)
                            ))
                            currentDate = sunday.plus(1, DateTimeUnit.DAY) // Skip to Monday
                            count++
                            continue
                        }
                    }
                    
                    // Generate label for single day
                    val label = generateLabel(currentDate, today)
                    daySuggestions.add(DaySuggestion.DateBased(
                        label = label,
                        dateRange = DateRange.singleDay(currentDate)
                    ))
                    
                    currentDate = currentDate.plus(1, DateTimeUnit.DAY)
                    count++
                }
            }
        }
        
        // Always add "Custom" as the last option (FR-034)
        daySuggestions.add(DaySuggestion.Custom)
        
        return daySuggestions
    }

    private fun generateLabel(date: LocalDate, today: LocalDate): String {
        val daysFromToday = today.daysUntil(date)
        
        return when (daysFromToday) {
            1 -> "Tomorrow"
            2 -> "The day after tomorrow"
            in 3..6 -> date.dayOfWeek.toDisplayName()
            else -> {
                // For dates more than 6 days away, show weekday name
                date.dayOfWeek.toDisplayName()
            }
        }
    }

    private fun DayOfWeek.toDisplayName(): String {
        return name.lowercase().replaceFirstChar { it.uppercase() }
    }

    private fun generateDateSequence(start: LocalDate, endInclusive: LocalDate): List<LocalDate> {
        val dates = mutableListOf<LocalDate>()
        var current = start
        while (current <= endInclusive) {
            dates.add(current)
            current = current.plus(1, DateTimeUnit.DAY)
        }
        return dates
    }
}
