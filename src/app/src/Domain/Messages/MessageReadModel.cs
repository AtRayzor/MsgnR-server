using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Domain.Messages;

public sealed record ConversationMessageReadModel(
    MessageId Id,
    IdempotencyId IdempotencyId,
    ConversationId ConversationId,
    MessageText Text,
    MessageSenderId SenderId,
    CommentParentId? ParentId,
    CommentId[] CommentIds,
    DisplayName SenderDisplayName,
    MessageImageReadModel[] Photos,
    ReactionReadModel[] Reactions,
    DateTimeOffset SentAt,
    DateTimeOffset? EditedAt,
    DateTimeOffset ResourceCreatedAt,
    DateTimeOffset? ResourceUpdatedAt,
    DateTimeOffset? ResourceDeletedAt
) : BulkQueryReadModel, IBulkQueryReadModel<MessageId>, ISyncReadModel<MessageId>;
