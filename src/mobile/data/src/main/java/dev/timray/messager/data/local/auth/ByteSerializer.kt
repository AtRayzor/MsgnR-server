package dev.timray.messager.data.local.auth

import androidx.datastore.core.Serializer
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.InputStream
import java.io.OutputStream

internal class ByteSerializer : Serializer<ByteArray> {
    override suspend fun readFrom(input: InputStream): ByteArray =
        suspendCancellableCoroutine { continuation ->
            val bytes = input.readAllBytes()

            continuation.resumeWith(Result.success(bytes))
        }

    override suspend fun writeTo(
        t: ByteArray,
        output: OutputStream,
    ) = suspendCancellableCoroutine { continuation ->
        output.write(t)
        continuation.resumeWith(Result.success(Unit))
    }

    override val defaultValue: ByteArray
        get() = ByteArray(0)
}
