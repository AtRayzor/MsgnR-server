package dev.timray.messager.utils

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.periodUntil
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

fun formatDisplayTimeOffset(
    dateTime: LocalDateTime,
    now: Instant = Clock.System.now(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String = formatDisplayTimeOffset(dateTime.toInstant(timeZone), now)

fun formatDisplayTimeOffset(
    timeMillis: Long,
    now: Instant = Clock.System.now(),
): String = formatDisplayTimeOffset(Instant.fromEpochMilliseconds(timeMillis), now)

fun formatDisplayTimeOffset(
    time: Instant,
    now: Instant = Clock.System.now(),
): String {
    val period = time.periodUntil(now, TimeZone.currentSystemDefault())

    if (period.years > 4) {
        return time.toLocalDateTime(TimeZone.currentSystemDefault()).date.format(
            longDateFormater,
        )
    }

    if (period.years >= 1) return "${period.years} y"
    if (period.months >= 1) return "${period.months} mon"
    if (period.days >= 1) return "${period.days} d"
    if (period.hours >= 1) return "${period.hours} h"
    if (period.minutes >= 1) return "${period.minutes} m"
    return "now"
}

fun formatDateAndTime(timeUtcMillis: Long): Pair<String, String> {
    val dateTime =
        Instant
            .fromEpochMilliseconds(timeUtcMillis)
            .toLocalDateTime(TimeZone.currentSystemDefault())

    return formatDate(dateTime.date) to formatDisplayTime(dateTime)
}

fun formatDate(
    date: LocalDate,
    current: LocalDate =
        Clock.System
            .now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date,
) = if (
    date.year == current.year ||
    (current.year - date.year == 1 && date.month.ordinal > 9 && current.month.ordinal < 3)
) {
    date.format(shortDateFormater)
} else {
    date.format(longDateFormater)
}

fun formatDisplayTime(time: LocalDateTime) = time.format(displayTimeFormater)
