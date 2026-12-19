package dev.timray.messager.services.data.local.mappers

import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.data.local.db.QueryByResourceId
import dev.timray.messager.data.local.db.QueryUserProfile
import dev.timray.messager.data.local.db.User
import dev.timray.messager.data.local.db.UserProfile
import dev.timray.messager.data.local.dtos.LocalUserProfileQueryDto
import dev.timray.messager.data.remote.contracts.accounts.NewUserInfoQueryResponse
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommandPayload
import dev.timray.messager.services.local.SyncOperation
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalCreateOutboxItemDto
import dev.timray.messager.services.local.data.dtos.LocalCreateProfileCommandDto
import dev.timray.messager.services.local.data.dtos.LocalImageQueryDto
import dev.timray.messager.services.local.data.dtos.LocalUserInfoQueryDto
import dev.timray.messager.utils.dateFormatter
import dev.timray.messager.utils.toUrlSafeBase64
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
fun NewUserInfoQueryResponse.toUserEntity(): User =
    Clock.System
        .now()
        .toEpochMilliseconds()
        .let { createdAt ->
            User(
                id = Uuid.generateV7().toUrlSafeBase64(),
                remoteId = accountId,
                resourceId = resourceId,
                addressBookId = addressBookId,
                profileId = profileId,
                email = email,
                fallbackColor = fallbackColor,
                accountStatus = accountStatus,
                emailStatus = emailStatus,
                createdAt = createdAt,
                updatedAt = null,
                deletedAt = null,
                userCreatedAt = createdAt,
                userUpdatedAt = null,
            )
        }

fun QueryByResourceId.toInfoDTO() =
    LocalUserInfoQueryDto(
        id = id,
        accountId = remoteId,
        resourceId = resourceId,
        profileId = profileId,
        email = email,
        fallbackColor = fallbackColor,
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
        userAvatar =
            if (url != null && altText != null) {
                PhotoInfo(
                    src = url,
                    altText = altText,
                )
            } else {
                null
            },
        birthdate = LocalDate.parse(birthdate, dateFormatter),
    )

@OptIn(ExperimentalUuidApi::class)
fun LocalCreateProfileCommandDto.toEntity(userId: String): UserProfile =
    Clock.System
        .now()
        .toEpochMilliseconds()
        .let { createdAt ->
            UserProfile(
                id = Base64.encode(Uuid.generateV7().toByteArray()),
                userId = userId,
                resourceId = resourceId,
                profileId = profileId,
                givenName = givenName,
                familyName = familyName,
                displayName = displayName,
                phoneNumber = phoneNumber,
                birthdate = birthdate.format(dateFormatter),
                createdAt = createdAt,
                updatedAt = null,
                profileCreatedAt = createdAt,
                profileUpdatedAt = null,
            )
        }

fun LocalCreateProfileCommandDto.toSyncDTO() =
    LocalCreateOutboxItemDto(
        type = SyncEntityType.USER_PROFILE,
        operation = SyncOperation.CREATED,
        json = Json.encodeToString(toContract()),
        createdAt = Clock.System.now().toEpochMilliseconds(),
    )

private fun LocalCreateProfileCommandDto.toContract(): CreateProfileCommand =
    CreateProfileCommand(
        payload =
            CreateProfileCommandPayload(
                profileId = profileId,
                givenName = givenName,
                familyName = familyName,
                displayName = displayName,
                birthdate = birthdate.format(dateFormatter),
                phoneNumber = phoneNumber,
            ),
    )
