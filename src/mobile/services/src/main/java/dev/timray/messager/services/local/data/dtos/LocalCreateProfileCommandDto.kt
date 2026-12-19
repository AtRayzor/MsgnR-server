package dev.timray.messager.services.local.data.dtos

import dev.timray.messager.utils.toUrlSafeBase64
import kotlinx.datetime.LocalDate
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class LocalCreateProfileCommandDto(
    val resourceId: String,
    val profileId: String = Uuid.generateV7().toUrlSafeBase64(),
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val birthdate: LocalDate,
    val phoneNumber: String?,
)
