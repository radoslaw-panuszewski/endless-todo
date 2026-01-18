package dev.panuszewski.endlesstodo

import dev.panuszewski.endlesstodo.domain.DateLabelService
import dev.panuszewski.endlesstodo.domain.DateRange
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals

class DateLabelServiceTest {

    private val service = DateLabelService()

    @Test
    fun todayReturnsTodayLabel() {
        val today = LocalDate(2026, 1, 18)
        val dateRange = DateRange.singleDay(today)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("Today", result)
    }

    @Test
    fun tomorrowReturnsTomorrowLabel() {
        val today = LocalDate(2026, 1, 18)
        val tomorrow = today.plus(1, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(tomorrow)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("Tomorrow", result)
    }

    @Test
    fun dayAfterTomorrowReturnsProperLabel() {
        val today = LocalDate(2026, 1, 18)
        val dayAfterTomorrow = today.plus(2, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(dayAfterTomorrow)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("The day after tomorrow", result)
    }

    @Test
    fun yesterdayReturnsYesterdayLabel() {
        val today = LocalDate(2026, 1, 18)
        val yesterday = today.minus(1, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(yesterday)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("Yesterday", result)
    }

    @Test
    fun dayBeforeYesterdayReturnsProperLabel() {
        val today = LocalDate(2026, 1, 18)
        val dayBeforeYesterday = today.minus(2, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(dayBeforeYesterday)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("The day before yesterday", result)
    }

    @Test
    fun threeDaysFutureReturnsWeekdayName() {
        val today = LocalDate(2026, 1, 18)
        val threeDaysLater = today.plus(3, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(threeDaysLater)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("Wednesday", result)
    }

    @Test
    fun sixDaysFutureReturnsWeekdayName() {
        val today = LocalDate(2026, 1, 18)
        val sixDaysLater = today.plus(6, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(sixDaysLater)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("Saturday", result)
    }

    @Test
    fun threeDaysPastReturnsLastWeekdayName() {
        val today = LocalDate(2026, 1, 18)
        val threeDaysAgo = today.minus(3, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(threeDaysAgo)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("Last Thursday", result)
    }

    @Test
    fun sevenDaysPastReturnsLastWeekdayName() {
        val today = LocalDate(2026, 1, 18)
        val sevenDaysAgo = today.minus(7, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(sevenDaysAgo)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("Last Sunday", result)
    }

    @Test
    fun moreThanSevenDaysFutureReturnsMonthDayFormat() {
        val today = LocalDate(2026, 1, 18)
        val tenDaysLater = today.plus(10, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(tenDaysLater)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("January, 28th", result)
    }

    @Test
    fun moreThanSevenDaysPastReturnsMonthDayFormat() {
        val today = LocalDate(2026, 1, 18)
        val tenDaysAgo = today.minus(10, DateTimeUnit.DAY)
        val dateRange = DateRange.singleDay(tenDaysAgo)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("January, 8th", result)
    }

    @Test
    fun differentYearIncludesYear() {
        val today = LocalDate(2026, 1, 18)
        val nextYear = LocalDate(2027, 3, 15)
        val dateRange = DateRange.singleDay(nextYear)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("March, 15th, 2027", result)
    }

    @Test
    fun previousYearIncludesYear() {
        val today = LocalDate(2026, 1, 18)
        val lastYear = LocalDate(2025, 12, 25)
        val dateRange = DateRange.singleDay(lastYear)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("December, 25th, 2025", result)
    }

    @Test
    fun weekendRangeReturnsWeekend() {
        val today = LocalDate(2026, 1, 18)
        val saturday = LocalDate(2026, 1, 24)
        val dateRange = DateRange.weekend(saturday)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("Weekend", result)
    }

    @Test
    fun ordinalSuffixForFirst() {
        val today = LocalDate(2026, 1, 18)
        val date = LocalDate(2026, 3, 1)
        val dateRange = DateRange.singleDay(date)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("March, 1st", result)
    }

    @Test
    fun ordinalSuffixForSecond() {
        val today = LocalDate(2026, 1, 18)
        val date = LocalDate(2026, 3, 2)
        val dateRange = DateRange.singleDay(date)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("March, 2nd", result)
    }

    @Test
    fun ordinalSuffixForThird() {
        val today = LocalDate(2026, 1, 18)
        val date = LocalDate(2026, 3, 3)
        val dateRange = DateRange.singleDay(date)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("March, 3rd", result)
    }

    @Test
    fun ordinalSuffixForEleventh() {
        val today = LocalDate(2026, 1, 18)
        val date = LocalDate(2026, 3, 11)
        val dateRange = DateRange.singleDay(date)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("March, 11th", result)
    }

    @Test
    fun ordinalSuffixForTwentyFirst() {
        val today = LocalDate(2026, 1, 18)
        val date = LocalDate(2026, 3, 21)
        val dateRange = DateRange.singleDay(date)

        val result = service.getDisplayName(dateRange, today)

        assertEquals("March, 21st", result)
    }
}
