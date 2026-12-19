package dev.timray.messager.services.local.data.mappings

import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.local.data.dtos.LocalUserInfoQueryDto

fun LocalUserInfoQueryDto.toUserInfo(): UserInfo.Loaded =
    when {
        emailStatus == EmailStatus.Unverified -> {
            UserInfo.NotOnboarded.EmailUnverified(
                email = email,
                resourceId = resourceId,
            )
        }

        emailStatus == EmailStatus.Modified -> {
            UserInfo.NotOnboarded.EmailModified(
                email = email,
                resourceId = resourceId,
            )
        }

        accountStatus == AccountStatus.Suspended -> {
            UserInfo.NotOnboarded.AccountSuspended(
                email = email,
                resourceId = resourceId,
                emailStatus = emailStatus,
            )
        }

        accountStatus == AccountStatus.Created -> {
            UserInfo.NotOnboarded.RequiresOnboarding(
                email = email,
                resourceId = resourceId,
                emailStatus = emailStatus,
            )
        }

        displayName != null && profileId != null -> {
            UserInfo.Onboarded(
                localId = id,
                displayName = displayName,
                email = email,
                resourceId = resourceId,
                profileId = profileId,
                fallbackColor = fallbackColor,
                avatarPhoto =
                    if (avatarPhoto !=
                        null
                    ) {
                        PhotoInfo(
                            src = avatarPhoto.url,
                            altText = avatarPhoto.altText,
                        )
                    } else {
                        null
                    },
                accountStatus = accountStatus,
                emailStatus = emailStatus,
            )
        }

        else -> {
            error("Invalid user info.")
        }
    }
