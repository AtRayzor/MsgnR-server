package dev.timray.messager.services.remote.data.dtos.accounts

data class UpdatedUserInfoQueryResponseDto(
    val email: String,
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String,
)
