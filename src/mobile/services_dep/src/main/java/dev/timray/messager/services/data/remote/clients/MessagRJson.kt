package dev.timray.messager.services.data.remote.clients

import kotlinx.serialization.json.Json

/**
 * Shared [Json] configuration for every generated client and model in this package tree.
 *
 * `classDiscriminator = "$type"` matches the server's OpenAPI discriminator property name, so
 * `sealed interface` model hierarchies serialize/deserialize without needing an explicit
 * `$type`-backed property on each variant.
 */
val messageRJson: Json =
    Json {
        classDiscriminator = "\$type"
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }
