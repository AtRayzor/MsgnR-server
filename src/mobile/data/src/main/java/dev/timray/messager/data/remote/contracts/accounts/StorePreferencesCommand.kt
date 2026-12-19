package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class StorePreferencesCommandPayload(
    val encodedData: String,
)

@Serializable
data class StorePreferencesCommand(
    val payload: dev.timray.messager.services.data.remote.contracts.accounts.StorePreferencesCommandPayload,
)
