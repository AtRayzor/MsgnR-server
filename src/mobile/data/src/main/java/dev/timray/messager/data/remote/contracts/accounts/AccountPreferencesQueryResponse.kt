package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class AccountPreferencesQueryResponse(
    val encodedData: String,
)
