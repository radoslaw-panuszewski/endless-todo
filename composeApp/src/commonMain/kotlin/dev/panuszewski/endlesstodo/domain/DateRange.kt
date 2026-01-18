package dev.panuszewski.endlesstodo.domain

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

data class DateRange(
    val start: LocalDate,
    val endInclusive: LocalDate
) {
    init {
        require(start <= endInclusive) { "start must be <= endInclusive" }
    }

    val isSingleDay: Boolean get() = start == endInclusive

    fun contains(date: LocalDate): Boolean = date in start..endInclusive

    companion object {
        fun singleDay(date: LocalDate) = DateRange(date, date)

        fun weekend(saturday: LocalDate): DateRange {
            require(saturday.dayOfWeek == DayOfWeek.SATURDAY) { "Must be Saturday" }
            return DateRange(saturday, saturday.plus(1, DateTimeUnit.DAY))
        }

        fun week(monday: LocalDate): DateRange {
            require(monday.dayOfWeek == DayOfWeek.MONDAY) { "Must be Monday" }
            return DateRange(monday, monday.plus(6, DateTimeUnit.DAY))
        }
    }
}
