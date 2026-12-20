using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public closed record BulkSendMessagesSubRequestDto(MessageText Text)
{
    public sealed record New(
        MessageId Id,
        IdempotencyId IdempotencyId,
        MessageSenderId SenderId,
        ConversationId ConversationId,
        MessageText Text,
        DateTimeOffset SentAt,
        CommentParentId? ParentId,
        DateTimeOffset ResourceCreatedAt
    ) : BulkSendMessagesSubRequestDto(Text);

    public sealed record Edited(
        MessageId Id,
        MessageText Text,
        DateTimeOffset EditedAt,
        DateTimeOffset ResourceUpdatedAt
    ) : BulkSendMessagesSubRequestDto(Text);
}

public closed record BulkSendMessagesRequestDto : IUseCaseRequest
{
    public sealed record New(IEnumerable<BulkSendMessagesSubRequestDto.New> SubRequests)
        : BulkSendMessagesRequestDto;

    public sealed record Edited(IEnumerable<BulkSendMessagesSubRequestDto.Edited> SubRequests)
        : BulkSendMessagesRequestDto;
}
