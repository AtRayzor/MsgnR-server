using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public interface ISendMessageRequestDto
{
    MessageId Id { get; }
    IdempotencyId IdempotencyId { get; }
    MessageSenderId SenderId { get; }
    ConversationId ConversationId { get; }
    UserAccountId? TargetUserId { get; }
    CommentParentId? ParentId { get; }
    MessageText Text { get; }
    DateTimeOffset SentAt { get; }
    DateTimeOffset? EditedAt { get; }
}