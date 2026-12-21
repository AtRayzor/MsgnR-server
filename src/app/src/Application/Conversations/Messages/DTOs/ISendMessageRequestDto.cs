using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Messages;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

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
