package dev.timray.messager.data.dtos.accounts

import kotlinx.datetime.LocalDate

data class  CreateProfileRequestDto(
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val phoneNumber: String,
    val birthdate: LocalDate
)
