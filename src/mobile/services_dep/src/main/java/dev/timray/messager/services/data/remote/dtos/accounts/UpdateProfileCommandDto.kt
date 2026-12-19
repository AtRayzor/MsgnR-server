package dev.timray.messager.data.remote.dtos.accounts

import kotlinx.datetime.LocalDate

data class UpdateProfileCommandDto(
    val givenName: String?,
    val familyName: String?,
    val displayName: String?,
    val email: String?,
    val phoneNumber: String?,
    val birthdate: LocalDate?,
)
