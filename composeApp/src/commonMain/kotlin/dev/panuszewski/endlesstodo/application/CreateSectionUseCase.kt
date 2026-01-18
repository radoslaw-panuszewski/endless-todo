package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import kotlin.time.Clock
import kotlin.time.Instant

class CreateSectionUseCase(
    private val repository: TodoSectionRepository,
    private val clock: () -> Instant? = { Clock.System.now() }
) {
    suspend fun execute(dateRange: DateRange): TodoSectionId {
        val name = generateName(dateRange)
        val section = TodoSection.dateBased(
            name = name,
            dateRange = dateRange,
            createdAt = clock()
        )
        repository.save(section)
        return section.id
    }

    private fun generateName(dateRange: DateRange): String {
        // Check if it's a weekend (Saturday-Sunday range)
        if (!dateRange.isSingleDay) {
            val start = dateRange.start
            val end = dateRange.endInclusive
            if (start.dayOfWeek == kotlinx.datetime.DayOfWeek.SATURDAY &&
                end.dayOfWeek == kotlinx.datetime.DayOfWeek.SUNDAY) {
                return "Weekend"
            }
        }
        
        // Default: format as "Month Day, Year"
        val start = dateRange.start
        val monthName = start.month.name.lowercase().replaceFirstChar { it.uppercase() }
        return "$monthName ${start.dayOfMonth}, ${start.year}"
    }
}
