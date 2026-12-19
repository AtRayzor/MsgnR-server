using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public closed record SendMessageRequestDto(MessageText Text) : IUseCaseRequest;

public sealed record SendNewMessageRequestDto(
    MessageId Id,
    ConversationId ConversationId,
    IdempotencyId IdempotencyId,
    MessageSenderId SenderId,
    CommentParentId? ParentId,
    MessageText Text,
    DateTimeOffset SentAt,
    DateTimeOffset ResourceCreatedAt
) : SendMessageRequestDto(Text);

public sealed record SendEditedMessageRequestDto(
    MessageId Id,
    MessageText Text,
    DateTimeOffset EditedAt,
    DateTimeOffset ResourceUpdatedAt
) : SendMessageRequestDto(Text);
