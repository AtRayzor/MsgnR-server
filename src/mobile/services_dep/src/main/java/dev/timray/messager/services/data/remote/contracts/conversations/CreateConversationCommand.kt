package dev.timray.messager.services.data.remote.contracts.conversations

import kotlinx.serialization.Serializable

@Serializable
data class CreateConversationCommandParams(
    val notify: Boolean = true,
)

@Serializable
data class CreateConversationCommandPayload(
    val ownerId: String,
    val initialMemberIds: List<String>,
    val groupName: String,
)

@Serializable
data class CreateConversationCommand(
    val param: CreateConversationCommandParams = CreateConversationCommandParams(),
    val payload: CreateConversationCommandPayload,
)

/*
public sealed record CreateConversationCommandPayload(
    string OwnerId,
    string[] InitialMemberIds,
    long ResourceCreatedAt,
    string? GroupName = null
);

public readonly record struct CreateConversationCommandParams(bool Notify = true);

public sealed record CreateConversationCommand(
    string AccountId,
    CreateConversationCommandParams Params,
    CreateConversationCommandPayload Payload
) :
    BoundContractWithClaim<CreateConversationCommand>,
    IContractWithAccountId,
    IContractWithParams<CreateConversationCommandParams>,
    ICommandContract<CreateConversationCommandPayload>;
 */
