package dev.timray.messager.statetree

import kotlin.io.encoding.Base64
import kotlin.uuid.Uuid

fun generateRandomId(): String {
    val bytes = Uuid.random().toByteArray()

    return Base64.encode(bytes).filter { it !in "=/" }
}
