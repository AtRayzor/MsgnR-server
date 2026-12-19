package dev.timray.messager.services.account

import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.core.accounts.EmailStatus
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.services.data.local.dtos.LocalUserInfoQueryDto

fun LocalUserInfoQueryDto.toUserInfo(): UserInfo.Loaded =
    when {
        emailStatus == EmailStatus.Unverified -> {
            UserInfo.NotOnboarded.EmailUnverified(
                email = email,
                resourceId = resourceId,
                accountStatus = accountStatus,
            )
        }

        emailStatus == EmailStatus.Modified -> {
            UserInfo.NotOnboarded.EmailModified(
                email = email,
                resourceId = resourceId,
                accountStatus = accountStatus,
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
                displayName = displayName,
                email = email,
                resourceId = resourceId,
                profileId = profileId,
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
