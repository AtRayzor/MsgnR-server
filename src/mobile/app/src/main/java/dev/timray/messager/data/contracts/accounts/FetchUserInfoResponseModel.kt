package dev.timray.messager.data.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class FetchUserInfoResponseModel(
    val accountId: String,
    val resourceId: String,
    val profileId: String?,
    val email: String,
    val displayName: String?,
    val accountStatus: String,
    val emailStatus: String
)
