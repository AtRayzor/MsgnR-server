using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Messages;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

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
