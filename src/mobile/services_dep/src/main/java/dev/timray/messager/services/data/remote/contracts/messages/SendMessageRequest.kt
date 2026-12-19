package dev.timray.messager.services.data.remote.contracts.messages

import kotlinx.serialization.Serializable

@Serializable
sealed interface SendMessageRequestParams {
    val senderId: String

    @Serializable
    data class InNewConversation(
        val idempotencyId: String,
        override val senderId: String,
        val targetId: String,
        val sentAt: Long,
        val parentId: String?,
    ) : SendMessageRequestParams

    @Serializable
    sealed interface InExistingConversation : SendMessageRequestParams {
        val conversationId: String
    }

    @Serializable
    data class New(
        val idempotencyId: String,
        override val conversationId: String,
        override val senderId: String,
        val sentAt: Long,
        val parentId: String?,
    ) : InExistingConversation

    @Serializable
    data class Edited(
        val id: String,
        override val conversationId: String,
        override val senderId: String,
        val editedAt: Long,
    ) : InExistingConversation
}

@Serializable
data class SendMessageRequestPayload(
    val text: String,
)

@Serializable
data class SendMessageRequest(
    val params: SendMessageRequestParams,
    val payload: SendMessageRequestPayload,
)

/*
public closed record SendMessageRequestParams(string SenderId)
{
    public sealed record InNewConversation(
        string IdempotencyId,
        string SenderId,
        string TargetId,
        long SentAt,
        string? ParentId
    ) : SendMessageRequestParams(SenderId);

    public closed record InExistingConversation(
        string ConversationId,
        string SenderId
    )
        : SendMessageRequestParams(SenderId);

    public sealed record New(
        string IdempotencyId,
        string SenderId,
        string ConversationId,
        long SentAt,
        string? ParentId
    ) : InExistingConversation(ConversationId, SenderId);

    public sealed record Edited(
        string Id,
        string SenderId,
        string ConversationId,
        long EditedAt
    )
        : InExistingConversation(ConversationId, SenderId);
}

public readonly record struct SendMessageRequestPayload(string Text);

public sealed record SendMessageRequest(
    string AccountId,
    SendMessageRequestParams Params,
    SendMessageRequestPayload Payload
)
    : IContractWithAccountId, IContractWithParams<SendMessageRequestParams>,
        ICommandContract<SendMessageRequestPayload>;

 */
