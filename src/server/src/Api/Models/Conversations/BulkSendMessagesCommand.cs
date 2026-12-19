using Mediator;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Conversations;

public closed record BulkSendMessageSubRequestParams(string SenderId)
{
    public sealed record New(
        string Id,
        string IdempotencyId,
        string SenderId,
        string ConversationId,
        long SentAt,
        string? ParentId,
        long ResourceCreatedAt
    ) : BulkSendMessageSubRequestParams(SenderId);

    public sealed record Edited(string Id, string SenderId, long EditedAt, long ResourceUpdatedAt)
        : BulkSendMessageSubRequestParams(SenderId);

    public sealed record SoftDeleted(string Id, string SenderId, long EditedAt)
        : BulkSendMessageSubRequestParams(SenderId);
}

public sealed record BulkSendMessageSubRequestPayload(string Text);

public sealed record BulkSendMessagesSubRequest<TParams>(
    BulkSendMessageSubRequestPayload Payload,
    TParams Params
) : IContractWithParams<TParams>, ICommandContract<BulkSendMessageSubRequestPayload>
    where TParams : BulkSendMessageSubRequestParams;

public sealed record BulkSendMessagesRequest(
    string AccountId,
    IEnumerable<BulkSendMessagesSubRequest<BulkSendMessageSubRequestParams.New>> New,
    IEnumerable<BulkSendMessagesSubRequest<BulkSendMessageSubRequestParams.Edited>> Updated
)
    : IContractWithAccountId,
        IContractWithSubRequests<
            BulkSendMessagesSubRequest<BulkSendMessageSubRequestParams.New>,
            BulkSendMessagesSubRequest<BulkSendMessageSubRequestParams.Edited>
        >;
