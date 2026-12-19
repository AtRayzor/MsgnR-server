package dev.timray.messager.services.data.remote.contracts.accounts

data class UpdatedUserQueryResponse(
    val resourceId: String,
    val email: String,
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String,
)
