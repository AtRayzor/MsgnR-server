package dev.timray.messager.services.data.remote.contracts.messages

import kotlinx.serialization.Serializable

@Serializable
data class AddMessageReactionCommandParams(
    val conversationId: String,
    val messageId: String,
)

@Serializable
data class AddMessageReactionCommandPayload(
    val reactorId: String,
    val symbol: String,
)

@Serializable
data class AddMessageReactionCommand(
    val params: AddMessageReactionCommandParams,
    val payload: AddMessageReactionCommandPayload,
)

/*
public readonly record struct AddMessageReactionCommandParams(
    string ConversationId,
    string MessageId
);

public sealed record AddOrUpdateReactionCommandPayload(
    string ReactorId,
    string Symbol
);

public sealed record AddMessageReactionCommand(
    AddOrUpdateReactionCommandPayload Payload,
    AddMessageReactionCommandParams Params
) :
    IContractWithParams<AddMessageReactionCommandParams>,
    ICommandContract<AddOrUpdateReactionCommandPayload>;
 */
