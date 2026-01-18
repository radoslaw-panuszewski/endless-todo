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
    private val dateLabelService: DateLabelService = DateLabelService()
) {
    fun execute(): Flow<List<SectionWithDisplayName>> {
        return repository.observeAll().map { sections ->
            val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
            sections.map { section ->
                SectionWithDisplayName(
                    section = section,
                    displayName = computeDisplayName(section, today)
                )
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
