package dev.timray.messager

import androidx.compose.material3.TimePicker
import dev.timray.messager.navigation.PublicBackStackKey
import dev.timray.messager.utils.formatDisplayTime
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatDisplayTimeTests {
    private val sentAt =
        LocalDateTime(
            year = 2026,
            month = 3,
            day = 5,
            hour = 12,
            minute = 0,
            second = 0,
            nanosecond = 0
        )
    private val sentAtMillis = sentAt.toEpochMilliseconds()

    @Test
    fun `period longer than 4 years formatted as date`() {
        val now = sentAt.copy(year = 2031, month = 5).toInstant(TimeZone.currentSystemDefault())
        val expected = "Mar 5, 2026"

        val result = formatDisplayTime(sentAtMillis, now)

        assertEquals(expected, result)
    }


    @Test
    fun `period between 1 - 4 years formatted as # yr`() {
        val now = sentAt.copy(year = 2028, month = 5).toInstant(TimeZone.currentSystemDefault())
        val expected = "2 y"

        val result = formatDisplayTime(sentAtMillis, now)

        assertEquals(expected, result)
    }


    @Test
    fun `period 1 month - 11 months  formatted as # mo`() {
        val now = sentAt.copy(month = 6).toInstant(TimeZone.currentSystemDefault())
        val expected = "3 mon"

        val result = formatDisplayTime(sentAtMillis, now)

        assertEquals(expected, result)
    }


    @Test
    fun `period less than 1 month or 30 days ago formatted as # d`() {
        val now = sentAt.copy(day = 20).toInstant(TimeZone.currentSystemDefault())
        val expected = "15 d"

        val result = formatDisplayTime(sentAtMillis, now)

        assertEquals(expected, result)
    }


    @Test
    fun `period 1 hour - 23 hr formatted as # h`() {
        val now = sentAt.copy(hour = 20).toInstant(TimeZone.currentSystemDefault())
        val expected = "8 h"

        val result = formatDisplayTime(sentAtMillis, now)

        assertEquals(expected, result)
    }


    @Test
    fun `period 1 minute - 59 min formatted as # m`() {
        val now = sentAt.copy(minute = 25).toInstant(TimeZone.currentSystemDefault())
        val expected = "25 m"

        val result = formatDisplayTime(sentAtMillis, now)

        assertEquals(expected, result)
    }



    @Test
    fun `periods less than 1 min ago formatted a 'now'`() {
        val now = sentAt.copy(second = 25).toInstant(TimeZone.currentSystemDefault())
        val expected = "now"

        val result = formatDisplayTime(sentAtMillis, now)

        assertEquals(expected, result)
    }
}

private fun LocalDateTime.toEpochMilliseconds() =
    toInstant(TimeZone.currentSystemDefault()).toEpochMilliseconds()

private fun LocalDateTime.copy(
    year: Int? = null,
    month: Int? = null,
    day: Int? = null,
    hour: Int? = null,
    minute: Int? = null,
    second: Int? = null,
    nanosecond: Int? = null
) =
    LocalDateTime(
        year = year ?: this.year,
        month = month ?: this.month.number,
        day = day ?: this.day,
        hour = hour ?: this.hour,
        minute = minute ?: this.minute,
        second = second ?: this.second,
        nanosecond = nanosecond ?: this.nanosecond
    )