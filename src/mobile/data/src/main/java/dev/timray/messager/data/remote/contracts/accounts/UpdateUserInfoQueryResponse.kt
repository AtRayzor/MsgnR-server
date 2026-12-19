package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserInfoQueryResponse(
    val resourceId: String,
    val email: String,
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String,
    val createdAt: Long,
)
