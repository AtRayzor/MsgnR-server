using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Conversations;

public closed record SendMessageRequestParams(string SenderId)
{
    public sealed record New(
        string Id,
        string IdempotencyId,
        string SenderId,
        string ConversationId,
        long SentAt,
        string? ParentId,
        long ResourceCreatedAt
    ) : SendMessageRequestParams(SenderId);

    public sealed record Edited(
        string Id,
        string SenderId,
        string ConversationId,
        long EditedAt,
        long ResourceUpdatedAt
    ) : SendMessageRequestParams(SenderId);
}

public readonly record struct SendMessageRequestPayload(string Text);

public sealed record SendMessageRequest(
    string AccountId,
    SendMessageRequestParams Params,
    SendMessageRequestPayload Payload
)
    : BindableContract<SendMessageRequest>,
        IContractWithAccountId,
        IContractWithParams<SendMessageRequestParams>,
        ICommandContract<SendMessageRequestPayload>;
