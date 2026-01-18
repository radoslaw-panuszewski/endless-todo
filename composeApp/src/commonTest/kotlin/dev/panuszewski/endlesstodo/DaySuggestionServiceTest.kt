package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.application.DaySuggestion
import dev.panuszewski.endlesstodo.application.DaySuggestionService
import dev.panuszewski.endlesstodo.domain.DateRange
import dev.panuszewski.endlesstodo.domain.TodoSection
import dev.panuszewski.endlesstodo.domain.TodoSectionId
import dev.panuszewski.endlesstodo.domain.TodoSectionType
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DaySuggestionServiceTest {

    private val service = DaySuggestionService()

    // January 16, 2026 is a Friday
    private val friday = LocalDate(2026, 1, 16)
    
    private fun createDateBasedSection(name: String, dateRange: DateRange): TodoSection {
        return TodoSection(
            id = TodoSectionId(),
            name = name,
            dateRange = dateRange,
            type = TodoSectionType.DATE_BASED
        )
    }
    
    private fun List<DaySuggestion>.dateBasedSuggestions(): List<DaySuggestion.DateBased> {
        return filterIsInstance<DaySuggestion.DateBased>()
    }

    @Test
    fun `suggestions start from tomorrow when anchor is today`() {
        // Given
        val today = friday
        val anchorSection = createDateBasedSection(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        val existingSections = listOf(anchorSection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = anchorSection,
            existingSections = existingSections,
            today = today
        )

        // Then
        val dateSuggestions = suggestions.dateBasedSuggestions()
        assertTrue(dateSuggestions.isNotEmpty())
        val firstSuggestion = dateSuggestions.first()
        assertEquals(LocalDate(2026, 1, 17), firstSuggestion.dateRange.start)
    }

    @Test
    fun `suggestions exclude dates that already have sections`() {
        // Given
        val today = friday
        val todaySection = createDateBasedSection(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        val tomorrowSection = createDateBasedSection(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 17))
        )
        val existingSections = listOf(todaySection, tomorrowSection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = todaySection,
            existingSections = existingSections,
            today = today
        )

        // Then
        val suggestionDates = suggestions.dateBasedSuggestions().map { it.dateRange.start }
        assertFalse(suggestionDates.contains(LocalDate(2026, 1, 17)), "Tomorrow should be excluded")
    }

    @Test
    fun `suggestions include Tomorrow and The day after tomorrow labels`() {
        // Given - Wednesday January 14, 2026 (Tomorrow = Thursday, Day after = Friday)
        val wednesday = LocalDate(2026, 1, 14)
        val todaySection = createDateBasedSection(
            name = "Today",
            dateRange = DateRange.singleDay(wednesday)
        )
        val existingSections = listOf(todaySection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = todaySection,
            existingSections = existingSections,
            today = wednesday
        )

        // Then
        val labels = suggestions.map { it.label }
        assertTrue(labels.contains("Tomorrow"), "Tomorrow should be in suggestions: $labels")
        assertTrue(labels.contains("The day after tomorrow"), "The day after tomorrow should be in suggestions: $labels")
    }

    @Test
    fun `suggestions include Weekend option when Saturday is available`() {
        // Given - Friday January 16, 2026
        val today = friday
        val todaySection = createDateBasedSection(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        val existingSections = listOf(todaySection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = todaySection,
            existingSections = existingSections,
            today = today
        )

        // Then - Weekend should start on Saturday Jan 17
        val weekendSuggestion = suggestions.dateBasedSuggestions().find { it.label == "Weekend" }
        assertTrue(weekendSuggestion != null, "Weekend suggestion should be present")
        assertEquals(LocalDate(2026, 1, 17), weekendSuggestion.dateRange.start) // Saturday
        assertEquals(LocalDate(2026, 1, 18), weekendSuggestion.dateRange.endInclusive) // Sunday
    }

    @Test
    fun `suggestions include weekday names for 3-6 days in the future`() {
        // Given - Friday January 16, 2026
        val today = friday
        val todaySection = createDateBasedSection(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        val existingSections = listOf(todaySection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = todaySection,
            existingSections = existingSections,
            today = today
        )

        // Then - should include weekday names after the weekend
        // Jan 17 Sat, Jan 18 Sun -> Weekend
        // Jan 19 Mon, Jan 20 Tue, Jan 21 Wed, Jan 22 Thu
        val labels = suggestions.map { it.label }
        assertTrue(labels.contains("Monday"), "Monday should be in suggestions: $labels")
        assertTrue(labels.contains("Tuesday"), "Tuesday should be in suggestions: $labels")
        assertTrue(labels.contains("Wednesday"), "Wednesday should be in suggestions: $labels")
        assertTrue(labels.contains("Thursday"), "Thursday should be in suggestions: $labels")
    }

    @Test
    fun `suggestions start from next day after anchor section's date`() {
        // Given - Anchor is tomorrow (Saturday Jan 17)
        val today = friday
        val tomorrowSection = createDateBasedSection(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 17))
        )
        val existingSections = listOf(tomorrowSection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = tomorrowSection,
            existingSections = existingSections,
            today = today
        )

        // Then - first suggestion should be Sunday Jan 18
        val dateSuggestions = suggestions.dateBasedSuggestions()
        assertTrue(dateSuggestions.isNotEmpty())
        val firstSuggestion = dateSuggestions.first()
        assertEquals(LocalDate(2026, 1, 18), firstSuggestion.dateRange.start)
    }

    @Test
    fun `suggestions after weekend start from Monday`() {
        // Given - Anchor is Weekend (Sat Jan 17 - Sun Jan 18)
        val today = friday
        val saturday = LocalDate(2026, 1, 17)
        val weekendSection = createDateBasedSection(
            name = "Weekend",
            dateRange = DateRange.weekend(saturday)
        )
        val existingSections = listOf(weekendSection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = weekendSection,
            existingSections = existingSections,
            today = today
        )

        // Then - first suggestion should be Monday Jan 19
        val dateSuggestions = suggestions.dateBasedSuggestions()
        assertTrue(dateSuggestions.isNotEmpty())
        val firstSuggestion = dateSuggestions.first()
        assertEquals(LocalDate(2026, 1, 19), firstSuggestion.dateRange.start)
        assertEquals(DayOfWeek.MONDAY, firstSuggestion.dateRange.start.dayOfWeek)
    }

    @Test
    fun `returns only Custom suggestion when no gap exists between anchor and next section`() {
        // Given - Today and Tomorrow exist consecutively
        val today = friday
        val todaySection = createDateBasedSection(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        val tomorrowSection = createDateBasedSection(
            name = "Tomorrow",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 17))
        )
        // Important: anchor is Today, and Tomorrow immediately follows
        val existingSections = listOf(todaySection, tomorrowSection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = todaySection,
            existingSections = existingSections,
            today = today,
            nextSection = tomorrowSection
        )

        // Then - no date-based suggestions, only Custom
        assertEquals(1, suggestions.size)
        assertTrue(suggestions.first() is DaySuggestion.Custom)
    }

    @Test
    fun `suggestions are limited to gap between anchor and next section`() {
        // Given - Today (Fri) exists, and a section for Jan 20 (Tue) exists
        val today = friday
        val todaySection = createDateBasedSection(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        val jan20Section = createDateBasedSection(
            name = "Tuesday",
            dateRange = DateRange.singleDay(LocalDate(2026, 1, 20))
        )
        val existingSections = listOf(todaySection, jan20Section)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = todaySection,
            existingSections = existingSections,
            today = today,
            nextSection = jan20Section
        )

        // Then - only dates before Jan 20 should be available
        val suggestionDates = suggestions.dateBasedSuggestions().map { it.dateRange.start }
        assertTrue(suggestionDates.all { it < LocalDate(2026, 1, 20) })
    }
    
    @Test
    fun `suggestions always include Custom as last option`() {
        // Given
        val today = friday
        val todaySection = createDateBasedSection(
            name = "Today",
            dateRange = DateRange.singleDay(today)
        )
        val existingSections = listOf(todaySection)

        // When
        val suggestions = service.getSuggestions(
            anchorSection = todaySection,
            existingSections = existingSections,
            today = today
        )

        // Then
        assertTrue(suggestions.isNotEmpty())
        assertTrue(suggestions.last() is DaySuggestion.Custom)
        assertEquals("Custom", suggestions.last().label)
    }
}

