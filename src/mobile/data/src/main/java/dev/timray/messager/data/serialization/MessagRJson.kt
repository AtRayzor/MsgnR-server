package dev.timray.messager.services.data.serialization

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.ClassDiscriminatorMode
import kotlinx.serialization.json.Json

/**
 * Shared [Json] configuration for every generated client and model in this package tree.
 *
 * `classDiscriminator = "$type"` matches the server's OpenAPI discriminator property name, so
 * `sealed interface` model hierarchies serialize/deserialize without needing an explicit
 * `$type`-backed property on each variant.
 */
@OptIn(ExperimentalSerializationApi::class)
val messageRJson: Json =
    Json {
        classDiscriminatorMode = ClassDiscriminatorMode.POLYMORPHIC
        classDiscriminator = $$"$type"
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

@BindingContainer
@ContributesTo(AppScope::class)
object SerializationContributions {
    @Provides
    @SingleIn(AppScope::class)
    fun providesJson(): Json = messageRJson
}
