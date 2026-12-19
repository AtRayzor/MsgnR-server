package dev.timray.messager.data.remote.dtos.accounts

import kotlinx.datetime.LocalDate

data class CreateProfileCommandDto(
    val profileId: String,
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val birthdate: LocalDate,
    val phoneNumber: String?,
)
