package dev.timray.messager.data.remote.mappings

import dev.timray.messager.data.remote.contracts.accounts.UpdateEmailVerificationStatusRequest
import dev.timray.messager.data.remote.contracts.accounts.UpdateEmailVerificationStatusRequestPayload
import dev.timray.messager.data.remote.contracts.accounts.UpdatedEmailStatus
import dev.timray.messager.data.remote.dtos.accounts.CreateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.RegisterInstallationRequestDto
import dev.timray.messager.data.remote.dtos.accounts.RegistrationRequestDto
import dev.timray.messager.data.remote.dtos.accounts.SignInRequestDto
import dev.timray.messager.data.remote.dtos.accounts.StorePreferencesCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UpdateProfileCommandDto
import dev.timray.messager.data.remote.dtos.accounts.UploadAvatarRequestDto
import dev.timray.messager.services.data.remote.contracts.accounts.ConfirmTokensRequest
import dev.timray.messager.services.data.remote.contracts.accounts.ConfirmTokensRequestParams
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommandPayload
import dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommandResponse
import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensRequest
import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensRequestPayload
import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensResponse
import dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.RegisterInstallationRequestParams
import dev.timray.messager.services.data.remote.contracts.accounts.RegistrationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.RegistrationRequestParams
import dev.timray.messager.services.data.remote.contracts.accounts.RegistrationRequestPayload
import dev.timray.messager.services.data.remote.contracts.accounts.SignInRequest
import dev.timray.messager.services.data.remote.contracts.accounts.SignInRequestPayload
import dev.timray.messager.services.data.remote.contracts.accounts.SignInResponse
import dev.timray.messager.services.data.remote.contracts.accounts.StorePreferencesCommand
import dev.timray.messager.services.data.remote.contracts.accounts.StorePreferencesCommandPayload
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateCredentialsCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateCredentialsCommandPayload
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateProfileCommand
import dev.timray.messager.services.data.remote.contracts.accounts.UpdateProfileCommandPayload
import dev.timray.messager.services.data.remote.contracts.accounts.UploadAvatarRequest
import dev.timray.messager.services.data.remote.contracts.accounts.UploadAvatarRequestPayload
import dev.timray.messager.services.remote.data.dtos.accounts.AccountPreferencesQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.accounts.ConfirmTokensRequestDto
import dev.timray.messager.services.remote.data.dtos.accounts.CreateProfileCommandResponseDto
import dev.timray.messager.services.remote.data.dtos.accounts.DtoUpdatedEmailStatus
import dev.timray.messager.services.remote.data.dtos.accounts.RefreshTokensRequestDto
import dev.timray.messager.services.remote.data.dtos.accounts.RefreshTokensResponseDto
import dev.timray.messager.services.remote.data.dtos.accounts.SignInResponseDto
import dev.timray.messager.services.remote.data.dtos.accounts.UpdateCredentialsCommandDto
import dev.timray.messager.services.remote.data.dtos.accounts.UpdateEmailVerificationStatusDto
import dev.timray.messager.utils.dateFormatter
import kotlinx.datetime.format
import kotlinx.serialization.json.Json
import kotlin.uuid.ExperimentalUuidApi

fun dev.timray.messager.services.data.remote.contracts.accounts.AccountPreferencesQueryResponse.toDTO() =
    AccountPreferencesQueryResponseDto(
        Json.decodeFromString(encodedData),
    )

fun ConfirmTokensRequestDto.toCommand() =
    ConfirmTokensRequest(
        params =
            ConfirmTokensRequestParams(
                kind = kind,
                code = code,
                email = email,
            ),
    )

@OptIn(ExperimentalUuidApi::class)
fun CreateProfileCommandDto.toCommand() =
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

fun CreateProfileCommandResponse.toDTO() = CreateProfileCommandResponseDto(id = id)

fun RefreshTokensRequestDto.toRequest() =
    RefreshTokensRequest(
        payload =
            RefreshTokensRequestPayload(
                refreshToken = refreshToken,
            ),
    )

fun RefreshTokensResponse.toDTO() =
    RefreshTokensResponseDto(
        accessToken = accessToken,
        refreshToken = refreshToken,
    )

fun RegisterInstallationRequestDto.toRequest() =
    RegisterInstallationRequest(
        params = RegisterInstallationRequestParams(fid = fid),
    )

fun RegistrationRequestDto.toRequest(): RegistrationRequest {
    val payload =
        when (this) {
            is RegistrationRequestDto.CredentialsStage -> {
                RegistrationRequestPayload.CredentialsStage(
                    email = email,
                    password = password,
                    repeatedPassword = repeatedPassword,
                )
            }

            is RegistrationRequestDto.IdentityStage -> {
                RegistrationRequestPayload.IdentityStage(email = email)
            }
        }

    return RegistrationRequest(
        params = RegistrationRequestParams(clientId = clientId),
        payload = payload,
    )
}

fun SignInRequestDto.toRequest(): SignInRequest {
    val payload =
        when (this) {
            is SignInRequestDto.CredentialsStage -> {
                SignInRequestPayload.CredentialsStage(email = email, password = password)
            }

            is SignInRequestDto.IdentityStage -> {
                SignInRequestPayload.IdentityStage(email = email)
            }
        }

    return SignInRequest(
        payload = payload,
    )
}

fun SignInResponse.toDTO() =
    SignInResponseDto(
        accessToken = accessToken,
        refreshToken = refreshToken,
    )

fun StorePreferencesCommandDto.toCommand() =
    StorePreferencesCommand(
        payload =
            StorePreferencesCommandPayload(
                encodedData = Json.encodeToString(preferences),
            ),
    )

fun UpdateCredentialsCommandDto.toCommand() =
    UpdateCredentialsCommand(
        payload =
            UpdateCredentialsCommandPayload(
                email = email,
                password = password,
                repeatedPassword = repeatedPassword,
            ),
    )

fun UpdateProfileCommandDto.toCommand() =
    UpdateProfileCommand(
        payload =
            UpdateProfileCommandPayload(
                givenName = givenName,
                familyName = familyName,
                displayName = displayName,
                email = email,
                phoneNumber = phoneNumber,
                birthdate = birthdate?.format(dateFormatter),
            ),
    )

fun UploadAvatarRequestDto.toRequest() =
    UploadAvatarRequest(
        payload =
            UploadAvatarRequestPayload(
                fileName = fileName,
                altText = altText,
                description = description,
                data = data,
            ),
    )

fun UpdateEmailVerificationStatusDto.toRequest(): UpdateEmailVerificationStatusRequest =
    UpdateEmailVerificationStatusRequest(
        payload = UpdateEmailVerificationStatusRequestPayload(email = email, staus = staus.map()),
    )

private fun DtoUpdatedEmailStatus.map(): UpdatedEmailStatus =
    when (this) {
        DtoUpdatedEmailStatus.VERIFIED -> UpdatedEmailStatus.VERIFIED
        DtoUpdatedEmailStatus.MODIFIED -> UpdatedEmailStatus.MODIFIED
    }
