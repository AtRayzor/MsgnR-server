package dev.timray.messager.model

import dev.timray.messager.core.contacts.Contact
import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.timray.messager.services.local.data.dtos.LocalCreateContactDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactQueryResponseDto

fun LocalContactQueryDto.toContact(): Contact =
    Contact(
        id = id,
        resourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        avatarPhoto = avatarPhoto?.toPhotoInfo(),
        groupChatIds = groupChatIds,
        pairChatId = pairChatId,
        fallbackColor = fallbackColor,
    )

fun ContactQueryResponseDto.toContact(): Contact =
    Contact(
        id = id,
        resourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        avatarPhoto = avatarPhoto?.toPhotoInfo(),
        fallbackColor = fallbackColor,
    )

fun Contact.toDTO(): LocalCreateContactDto =
    LocalCreateContactDto(
        resourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
    )
