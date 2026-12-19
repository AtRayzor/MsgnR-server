package dev.timray.messager.services.auth

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

suspend fun <T, R> Flow<T>.waitForFirstOrNull(
    timeout: Duration = 500.milliseconds,
    block: suspend (T) -> R,
): R? = withTimeoutOrNull(timeout) { block(first()) }

suspend fun <T> Flow<T>.waitForFirstOrNull(timeout: Duration = 500.milliseconds) =
    waitForFirstOrNull(timeout = timeout) { value -> value }

suspend fun <T, R> Flow<T>.waitForFirstOrElse(
    timeout: Duration = 500.milliseconds,
    fallback: () -> R,
    block: (T) -> R,
): R = waitForFirstOrNull(timeout = timeout, block = block) ?: fallback()

suspend fun <T> Flow<T>.waitForFirstOrElse(
    timeout: Duration = 500.milliseconds,
    fallback: () -> T,
) = waitForFirstOrNull(timeout = timeout) ?: fallback()

suspend fun <T, R> Flow<T>.waitForFirstOrError(
    timeout: Duration = 500.milliseconds,
    messageFactory: () -> String = { "The operation timed out." },
    block: (T) -> R,
): R = waitForFirstOrNull(timeout = timeout, block = block) ?: error(messageFactory())

suspend fun <T, R> Flow<T>.waitForFirstOrError(
    timeout: Duration = 500.milliseconds,
    message: String = "The operation timed out.",
    block: (T) -> R,
): R =
    waitForFirstOrError(
        timeout = timeout,
        messageFactory = { message },
        block = block,
    )

suspend fun <T> Flow<T>.runOnFirst(
    timeout: Duration = 500.milliseconds,
    onTimeout: suspend () -> Unit = { },
    onSuccess: suspend (T) -> Unit,
) {
    when (val result = waitForFirstOrNull(timeout = timeout)) {
        null -> {
            onTimeout()
        }

        else -> {
            onSuccess(result)
        }
    }
}
