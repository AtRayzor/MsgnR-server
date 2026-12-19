package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.data.serialization.messageRJson
import io.ktor.client.statement.bodyAsText
import io.ktor.util.reflect.TypeInfo
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer
import kotlin.reflect.typeOf

/**
 * Thin, lazily-decoding wrapper around a ktor [io.ktor.client.statement.HttpResponse].
 *
 * Decoding never throws on construction: callers branch on [status]/[success] first, then pull
 * whichever body shape (success or error) applies via [body] or [typedBody].
 */
class HttpResponse<T>
    @PublishedApi
    internal constructor(
        private val raw: io.ktor.client.statement.HttpResponse,
        private val decode: suspend (String) -> T,
    ) {
        val status: Int get() = raw.status.value
        val success: Boolean get() = status in 200..299

        suspend fun body(): T = decode(raw.bodyAsText())

        @Suppress("UNCHECKED_CAST")
        suspend fun <R> typedBody(typeInfo: TypeInfo): R {
            val serializer =
                messageRJson
                    .serializersModule
                    .serializer(requireNotNull(typeInfo.kotlinType)) as KSerializer<R>
            return messageRJson.decodeFromString(serializer, raw.bodyAsText())
        }

        companion object {
            inline fun <reified T> of(raw: io.ktor.client.statement.HttpResponse): HttpResponse<T> =
                HttpResponse(raw) { text ->
                    if (typeOf<T>() == typeOf<Unit>()) {
                        @Suppress("UNCHECKED_CAST")
                        Unit as T
                    } else {
                        messageRJson.decodeFromString(text)
                    }
                }

            fun <T> custom(
                raw: io.ktor.client.statement.HttpResponse,
                decode: suspend (String) -> T,
            ): HttpResponse<T> = HttpResponse(raw, decode)
        }
    }
