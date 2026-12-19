package dev.timray.messager.data.remote.mappings

import dev.timray.messager.core.settings.UserPreferences
import dev.timray.messager.data.remote.dtos.accounts.AccountPreferencesQueryResponseDto
import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.StorePreferencesCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateCredentialsCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UploadAvatarCommandDto
import dev.timray.messager.services.data.remote.contracts.accounts.AccountPreferencesQueryResponse
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommandPayload
import dev.timray.messager.services.data.remote.contracts.accounts.StorePreferencesCommand
import dev.timray.messager.services.data.remote.contracts.accounts.StorePreferencesCommandPayload
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateCredentialsCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateProfileCommandPayload
import dev.timray.messager.services.data.remote.contracts.accounts.UploadAvatarCommand
import dev.timray.messager.utils.base64Decode
import dev.timray.messager.utils.base64Encode
import dev.timray.messager.utils.dateFormatter
import kotlinx.datetime.format
import kotlinx.serialization.json.Json

fun CreateProfileCommandDto.toCommand() =
    CreateProfileCommand(
        CreateProfileCommandPayload(
            givenName = givenName,
            familyName = familyName,
            displayName = displayName,
            birthdate = birthdate.format(dateFormatter),
            phoneNumber = phoneNumber,
        ),
    )

fun UpdateProfileCommandDto.toCommand() =
    UpdateProfileCommand(
        UpdateProfileCommandPayload(
            givenName = givenName,
            familyName = familyName,
            displayName = displayName,
            email = email,
            phoneNumber = phoneNumber,
            birthdate = birthdate?.format(dateFormatter),
        ),
    )

fun StorePreferencesCommandDto.toCommand() =
    StorePreferencesCommand(
        StorePreferencesCommandPayload(
            base64Encode(Json.encodeToString(preferences)),
        ),
    )

fun UpdateCredentialsCommandDto.toCommand() = UpdateCredentialsCommand(this)

fun UploadAvatarCommandDto.toCommand() = UploadAvatarCommand(this)

fun AccountPreferencesQueryResponse.toDTO(): AccountPreferencesQueryResponseDto =
    base64Decode(encodedData)
        .let { json ->
            val userPreferences = Json.decodeFromString<UserPreferences>(json)
            AccountPreferencesQueryResponseDto(userPreferences)
        }
