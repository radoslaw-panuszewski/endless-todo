package dev.panuszewski.endlesstodo.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

class DateLabelService {

    fun getDisplayName(dateRange: DateRange, today: LocalDate): String {
        if (isWeekend(dateRange)) {
            return "Weekend"
        }

        if (!dateRange.isSingleDay) {
            return formatDateRange(dateRange, today)
        }

        val date = dateRange.start
        val daysDiff = today.daysUntil(date)

        return when (daysDiff) {
            0 -> "Today"
            1 -> "Tomorrow"
            2 -> "The day after tomorrow"
            -1 -> "Yesterday"
            -2 -> "The day before yesterday"
            in 3..6 -> date.dayOfWeek.toDisplayName()
            in -7..-3 -> "Last ${date.dayOfWeek.toDisplayName()}"
            else -> formatDate(date, today)
        }
    }

    private fun isWeekend(dateRange: DateRange): Boolean {
        if (dateRange.isSingleDay) return false
        val start = dateRange.start
        val end = dateRange.endInclusive
        return start.dayOfWeek == DayOfWeek.SATURDAY &&
            end == start.plus(1, DateTimeUnit.DAY) &&
            end.dayOfWeek == DayOfWeek.SUNDAY
    }

    private fun formatDateRange(dateRange: DateRange, today: LocalDate): String {
        val startFormatted = formatDate(dateRange.start, today)
        val endFormatted = formatDate(dateRange.endInclusive, today)
        return "$startFormatted - $endFormatted"
    }

    private fun formatDate(date: LocalDate, today: LocalDate): String {
        val monthName = date.month.name.lowercase().replaceFirstChar { it.uppercase() }
        val dayWithSuffix = "${date.dayOfMonth}${getOrdinalSuffix(date.dayOfMonth)}"

        return if (date.year != today.year) {
            "$monthName, $dayWithSuffix, ${date.year}"
        } else {
            "$monthName, $dayWithSuffix"
        }
    }

    private fun getOrdinalSuffix(day: Int): String {
        return when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }
    }

    private fun DayOfWeek.toDisplayName(): String {
        return name.lowercase().replaceFirstChar { it.uppercase() }
    }
}
