package dev.timray.messager.data.local.utils

import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ensureActive

context(scope: CoroutineScope)
internal inline fun <R> executeCatching(
    onFail: (Throwable) -> R,
    block: () -> R,
) {
    try {
        block()
    } catch (tr: Throwable) {
        if (tr is CancellationException) {
            scope.ensureActive()
            return
        }
        onFail(tr)
    }
}
