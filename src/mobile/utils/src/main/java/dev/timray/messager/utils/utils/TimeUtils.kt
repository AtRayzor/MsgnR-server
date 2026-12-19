package dev.timray.messager.utils

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

fun epochMillisToLocalDateTime(epochMillis: Long) =
    Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.currentSystemDefault())

fun epochMillisToLocalDateTimeOrNull(epochMillis: Long?) =
    if (epochMillis != null) {
        epochMillisToLocalDateTime(epochMillis)
    } else {
        null
    }

fun createTickFlow(interval: Duration = 2.minutes): Flow<Instant> =
    flow {
        emit(Clock.System.now())
        delay(interval)
    }
