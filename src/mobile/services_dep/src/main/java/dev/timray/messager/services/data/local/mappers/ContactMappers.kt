package dev.timray.messager.services.data.local.mappers

import dev.timray.messager.services.data.local.db.QueryByUserResourceId
import dev.timray.messager.services.data.local.dtos.LocalContactQueryDto
import dev.timray.messager.services.data.local.dtos.LocalImageQueryDto

fun QueryByUserResourceId.toDTO() =
    LocalContactQueryDto(
        id = id,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = displayName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        avatarPhoto =
            if (id_ != null) {
                LocalImageQueryDto(
                    id = id_,
                    url = url!!,
                    altText = altText!!,
                    description = description,
                )
            } else {
                null
            },
    )
