package dev.timray.messager.services.data.local.mappers

import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.data.local.dtos.LocalUserProfileQueryDto
import dev.timray.messager.services.data.local.db.QueryByResourceId
import dev.timray.messager.services.data.local.db.QueryUserProfile
import dev.timray.messager.services.data.local.dtos.LocalImageQueryDto
import dev.timray.messager.services.data.local.dtos.LocalUserInfoQueryDto

fun QueryByResourceId.toInfoDTO() =
    LocalUserInfoQueryDto(
        accountId = remoteId,
        resourceId = resourceId,
        profileId = profileId,
        email = email,
        displayName = displayName,
        accountStatus = accountStatus,
        emailStatus = emailStatus,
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

fun QueryUserProfile.toDTO() =
    LocalUserProfileQueryDto(
        profileId = profileId,
        email = email,
        givenName = givenName,
        familyName = familyName,
        displayName = displayName,
        phoneNumber = phoneNumber,
        userAvatar = PhotoInfo(src = url, altText = altText),
    )
