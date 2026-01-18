package dev.panuszewski.endlesstodo.application

import dev.panuszewski.endlesstodo.domain.DateLabelService
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionRepository
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

data class SectionWithDisplayName(
    val section: TodoSection,
    val displayName: String
)

class GetAllSectionsUseCase(
    private val repository: TodoSectionRepository,
    private val dateLabelService: DateLabelService = DateLabelService(),
    private val clock: Clock = Clock.System
) {
    /**
     * Returns all sections, filtering out empty DATE_BASED sections (except Today).
     * 
     * @param today Override for the current date (useful for testing). Defaults to system date.
     */
    fun execute(today: LocalDate? = null): Flow<List<SectionWithDisplayName>> {
        return repository.observeAll().map { sections ->
            val currentDate = today ?: clock.todayIn(TimeZone.currentSystemDefault())
            sections
                .filter { section -> shouldIncludeSection(section, currentDate) }
                .map { section ->
                    SectionWithDisplayName(
                        section = section,
                        displayName = computeDisplayName(section, currentDate)
                    )
                }
        }
    }
    
    /**
     * Determines if a section should be included in the results.
     * - CUSTOM sections are always included (even if empty)
     * - DATE_BASED sections are included if they have items OR if they contain today's date
     */
    private fun shouldIncludeSection(section: TodoSection, today: LocalDate): Boolean {
        return when (section.type) {
            TodoSectionType.CUSTOM -> true // Custom sections always shown
            TodoSectionType.DATE_BASED -> {
                val hasItems = !section.isEmpty
                val isToday = section.dateRange?.contains(today) == true
                hasItems || isToday
            }
        }
    }

    private fun computeDisplayName(section: TodoSection, today: LocalDate): String {
        return when (section.type) {
            TodoSectionType.DATE_BASED -> {
                section.dateRange?.let { dateRange ->
                    dateLabelService.getDisplayName(dateRange, today)
                } ?: section.name
            }
            TodoSectionType.CUSTOM -> section.name
        }
    }
}
