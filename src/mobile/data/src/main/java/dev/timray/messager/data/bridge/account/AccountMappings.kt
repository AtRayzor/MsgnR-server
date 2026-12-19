package dev.timray.messager.data.bridge.account

import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.data.local.db.User
import dev.timray.messager.data.local.db.UserProfile
import dev.timray.messager.data.remote.contracts.accounts.NewUserInfoQueryResponse
import dev.timray.messager.utils.toUrlSafeBase64
import kotlin.io.encoding.Base64
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal fun NewUserInfoQueryResponse.oUserEntity() =
    User(
        id = Base64.encode(Uuid.generateV7().toByteArray()),
        remoteId = accountId,
        resourceId = resourceId,
        profileId = profileId,
        addressBookId = addressBookId,
        createdAt = Clock.System.now().toEpochMilliseconds(),
        userCreatedAt = createdAt,
        accountStatus = accountStatus,
        emailStatus = emailStatus,
        deletedAt = null,
        updatedAt = null,
        userUpdatedAt = null,
        email = email,
        fallbackColor = fallbackColor,
    )

@OptIn(ExperimentalUuidApi::class)
internal fun NewUserInfoQueryResponse.toProfileEntityOrNull(userId: String) =
    when (accountStatus) {
        AccountStatus.Created -> {
            null
        }

        AccountStatus.Active, AccountStatus.Suspended -> {
            UserProfile(
                id = Uuid.generateV7().toUrlSafeBase64(),
                userId = userId,
                resourceId = resourceId,
                profileId = profileId,
                givenName = givenName!!,
                familyName = familyName!!,
                displayName = displayName!!,
                phoneNumber = phoneNumber,
                birthdate = birthdate!!,
                createdAt = Clock.System.now().toEpochMilliseconds(),
                updatedAt = null,
                profileCreatedAt = createdAt,
                profileUpdatedAt = null,
            )
        }
    }
