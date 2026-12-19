package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class UploadAvatarRequestPayload(
    val fileName: String,
    val altText: String,
    val description: String,
    val data: String,
)

@Serializable
data class UploadAvatarCommand(
    val payload: UploadAvatarRequestPayload,
)

/*
public sealed record UploadProfileAvatarCommandPayload(
    string FileName,
    string AltText,
    string? Description,
    string Data
);

public sealed record UploadProfileAvatarCommand(
    string AccountId,
    UploadProfileAvatarCommandPayload Payload
) : BoundContractWithClaim<UploadProfileAvatarCommand>,
    ICommandContract<UploadProfileAvatarCommandPayload>;
 */
