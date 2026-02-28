package dev.timray.messager.utils

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DateTimeFormat
import kotlinx.datetime.periodUntil
import kotlinx.datetime.toDateTimePeriod
import kotlinx.datetime.toLocalDateTime
import kotlin.math.round
import kotlin.time.Clock
import kotlin.time.Instant

fun formatDisplayTime(timeUtcMillis: Long, now: Instant = Clock.System.now()): String {
    val sentAtInstant = Instant.fromEpochMilliseconds(timeUtcMillis)
    val period = sentAtInstant.periodUntil(now, TimeZone.currentSystemDefault())

    if (period.years > 4) {
        return sentAtInstant.toLocalDateTime(TimeZone.currentSystemDefault()).date.format(
            displayDateFormater
        )
    }

    if(period.years >= 1) return "${period.years} y"
    if (period.months >= 1) return "${period.months} mon"
    if (period.days >= 1) return "${period.days} d"
    if (period.hours >= 1) return "${period.hours} h"
    if (period.minutes >= 1) return "${period.minutes} m"
    return "now"
}