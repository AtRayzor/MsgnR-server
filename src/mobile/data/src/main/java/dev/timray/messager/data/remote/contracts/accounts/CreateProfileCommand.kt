@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.services.data.remote.contracts.accounts

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@Serializable
data class CreateProfileCommandPayload(
    val profileId: String,
    val givenName: String,
    val familyName: String,
    val displayName: String,
    val birthdate: String,
    val phoneNumber: String?,
)

@Serializable
data class CreateProfileCommand(
    val payload: dev.timray.messager.services.data.remote.contracts.accounts.CreateProfileCommandPayload,
)

/*
public record CreateProfileCommandPayload(
    string GivenName,
    string FamilyName,
    string DisplayName,
    string? PhoneNumber,
    string Birthdate
);

public sealed record CreateProfileCommand(
    CreateProfileCommandPayload Payload,
    string AccountId
) : BoundContractWithClaim<CreateProfileCommand>, IContractWithAccountId,
    ICommandContract<CreateProfileCommandPayload>;
 */
