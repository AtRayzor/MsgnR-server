package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class UpdateCredentialsCommandPayload(
    val email: String,
    val password: String,
    val repeatedPassword: String,
)

@Serializable
data class UpdateCredentialsCommand(
    val payload: dev.timray.messager.services.data.remote.contracts.accounts.UpdateCredentialsCommandPayload,
)

/*
public sealed record UpdateCredentialsCommandPayload(
    string Email,
    string Password,
    string RepeatedPassword
);

public sealed record UpdateCredentialsCommand(
    string UserId,
    UpdateCredentialsCommandPayload Payload
)
    : IContractWithUserId, ICommandContract<UpdateCredentialsCommandPayload>;
 */
