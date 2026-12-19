package dev.timray.messager.utils

import kotlin.io.encoding.Base64
import kotlin.uuid.Uuid

fun Uuid.toUrlSafeBase64() = base64UrlSafeEncode(toByteArray())

fun base64UrlSafeEncode(bytes: ByteArray) =
    base64Encode(bytes)
        .replace('/', '-')
        .replace('+', '_')
        .trimEnd('=')

fun base64Encode(bytes: ByteArray): String {
    val paddedBytes =
        when (bytes.size % 4) {
            0, 2, 3 -> bytes
            else -> bytes + 0
        }

    return Base64.encode(paddedBytes)
}

fun base64Decode(base64: String): String {
    if (base64.isEmpty()) {
        return "{}"
    }

    val decodedBytes = Base64.decode(base64.toByteArray(Charsets.UTF_8))

    if (decodedBytes.isEmpty()) {
        return "{}"
    }

    return if (decodedBytes.last() != 0.toByte()) {
        String(decodedBytes, Charsets.UTF_8)
    } else {
        String(
            decodedBytes
                .dropLast(1)
                .toByteArray(),
            Charsets.UTF_8,
        )
    }
}
