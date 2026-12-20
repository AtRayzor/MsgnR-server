using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Image;

namespace MessageR.Server.Domain.Messages;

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
