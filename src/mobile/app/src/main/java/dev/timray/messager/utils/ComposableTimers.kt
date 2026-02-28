package dev.timray.messager.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

@Composable
fun rememberTimeTicks(
    tickLengthMillis: Long = 15_000,
    maxTicks: Long = Long.MAX_VALUE,
    running: Boolean = true
): Long {
    var ticks by remember { mutableLongStateOf(0L) }

    LaunchedEffect(tickLengthMillis, ticks) {
        while (running && ticks < maxTicks) {
            delay(tickLengthMillis)
            ticks++
        }
    }

    return ticks
}

@Composable
fun <T> rememberPeriodicallyUpdated(
    ticks: Long,
    source: () -> T
): T {
    val derived by remember(ticks) { derivedStateOf { source() } }

    return derived
}

@Composable
fun <T> rememberTimedUpdate(
    tickLengthMillis: Long = 15_000,
    maxTicks: Long = Long.MAX_VALUE,
    running: Boolean = true,
    source: () -> T
): T {
    val ticks = rememberTimeTicks(tickLengthMillis, maxTicks, running)
    val derived by remember(ticks) { derivedStateOf { source() } }

    return derived
}

@Composable
fun <T> rememberLocallyTimedUpdate(
    transform: (Long) -> Long = { it },
    source: () -> T
): T = rememberPeriodicallyUpdated(transform(localTicks.current)) { source() }

val localTicks = compositionLocalOf { 0L }