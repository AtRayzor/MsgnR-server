package dev.timray.messager.utils

import kotlin.io.encoding.Base64
import kotlin.random.Random
import kotlin.time.Clock

private const val RESTRICTED_CHARS = "+/="
fun generateClientId(): String {
    while (true) {
        val random = Random(Clock.System.now().epochSeconds)
        val bytes = random.nextBytes(25)
        val rawEncoded = Base64.encode(bytes)
        val filtered = rawEncoded.filter { it !in RESTRICTED_CHARS }

        if(filtered.length >= 8) {
            return filtered.take(8)
        }
    }
}