using System.Collections.Immutable;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;

namespace MessageR.Server.Domain.Messages;

public sealed class MessageRoot(MessageId id) : AggregateRoot<MessageId>(id), ISynchronizable
{
    public ConversationId ConversationId { get; private init; }
    public IdempotencyId IdempotencyId { get; private init; }
    public MessageSenderId SenderId { get; private init; }
    public MessageContent Content { get; private set; } = null!;
    public CommentParentId? ParentId { get; private set; }
    public CommentId[] CommentIds { get; private set; } = [];
    public DateTimeOffset SentAt { get; private set; }
    public DateTimeOffset? EditedAt { get; private set; }
    public ResourceStatus ResourceStatus { get; private set; }
    public DateTimeOffset ResourceCreatedAt { get; private init; }
    public DateTimeOffset? ResourceUpdatedAt { get; private set; }
    public DateTimeOffset? ResourceSoftDeletedAt { get; private set; }

    public ImmutableArray<MessageReactionId> RemovedReactionIds { get; private set; } = [];

    public void AddReaction(ReactionSymbol symbol, ReactorId reactorId)
    {
        Content = Content with
        {
            Reactions =
            [
                .. Content.Reactions,
                new MessageReaction(MessageReactionId.New(), symbol, reactorId),
            ],
        };
        Update();
    }

    public static MessageRoot Create(
        MessageId id,
        ConversationId conversationId,
        IdempotencyId idempotencyId,
        MessageSenderId senderId,
        MessageText text,
        DateTimeOffset sentAt,
        DateTimeOffset resourceCratedAt,
        DateTimeOffset? editedAt = null,
        CommentParentId? parentId = null,
        CommentId[]? commentIds = null,
        IEnumerable<MessageReaction>? messageReactions = null,
        DateTimeOffset? resourceUpdatedAt = null,
        DateTimeOffset? resourceDeletedAt = null
    ) =>
        new(id)
        {
            ConversationId = conversationId,
            IdempotencyId = idempotencyId,
            SenderId = senderId,
            Content = new MessageContent(
                Text: text,
                SentAt: sentAt,
                EditedAt: editedAt,
                Reactions: [.. messageReactions ?? []]
            ),
            ParentId = parentId,
            CommentIds = [.. commentIds ?? []],
            ResourceCreatedAt = resourceCratedAt,
            ResourceUpdatedAt = resourceUpdatedAt,
            ResourceSoftDeletedAt = resourceDeletedAt,
        };

    public static MessageRoot Create(
        Guid id,
        Guid conversationId,
        string idempotencyId,
        Guid senderId,
        string text,
        DateTimeOffset sentAt,
        DateTimeOffset resourceCratedAt,
        DateTimeOffset? editedAt = null,
        Guid? commentParentId = null,
        Guid[]? commentIds = null,
        MessageReaction[]? reactions = null,
        DateTimeOffset? resourceUpdatedAt = null,
        DateTimeOffset? resourceDeletedAt = null
    ) =>
        Create(
            MessageId.Create(id),
            ConversationId.Create(conversationId),
            IdempotencyId.CreateFromString(idempotencyId),
            MessageSenderId.Create(senderId),
            MessageText.CreateValue(text),
            sentAt,
            resourceCratedAt,
            editedAt,
            CommentParentId.CreateOrNull(commentParentId),
            [.. commentIds?.Select(cid => CommentId.Create(cid)) ?? []],
            reactions,
            resourceUpdatedAt,
            resourceDeletedAt
        );

    public static MessageRoot New(
        MessageId id,
        ConversationId conversationId,
        IdempotencyId idempotencyId,
        MessageSenderId senderId,
        MessageText text,
        DateTimeOffset sentAt,
        DateTimeOffset resourceCreatedAt,
        CommentParentId? parentId = null
    ) =>
        Create(id, conversationId, idempotencyId, senderId, text, sentAt, resourceCreatedAt)
            .Update(root => root.ResourceStatus = ResourceStatus.Created);

    public void SoftDelete() => SoftDelete(DateTimeOffset.UtcNow);

    public void SoftDelete(DateTimeOffset softDeletedAt)
    {
        ResourceSoftDeletedAt = softDeletedAt;
        ResourceStatus = ResourceStatus.Deleted;
    }

    public void UpdateText(
        MessageText text,
        DateTimeOffset editedAt,
        DateTimeOffset resourceUpdatedAt
    )
    {
        Content = Content with { Text = text, EditedAt = editedAt };
    }

    public void SetParentId(CommentParentId commentParentId)
    {
        if (ParentId == commentParentId)
        {
            return;
        }

        if (ParentId is not null && commentParentId != ParentId)
        {
            throw new ArgumentException("The message is already a comment for another message.");
        }

        ParentId = commentParentId;
    }

    public void AddComment(MessageRoot messageRoot)
    {
        messageRoot.SetParentId(Id.ToCommentParentId());
    }

    public void LoadReactions(IEnumerable<MessageReaction> reactions)
    {
        Content = Content with { Reactions = [.. reactions] };
    }

    public void AddReaction(
        ReactionSymbol symbol,
        ReactorId reactorId,
        DateTimeOffset resourceUpdatedAt
    )
    {
        Update(resourceUpdatedAt);
    }

    private void Update() => Update(DateTimeOffset.UtcNow);

    private void Update(DateTimeOffset updatedAt)
    {
        ResourceUpdatedAt = updatedAt;
        ResourceStatus = ResourceStatus.Updated;
    }

    public void RemoveReaction(ReactorId reactorId) =>
        RemoveReaction(reactorId, DateTimeOffset.UtcNow);

    public void RemoveReaction(ReactorId reactorId, DateTimeOffset resourceUpdatedAt)
    {
        var length = Content.Reactions.Length;

        Content = Content with
        {
            Reactions = [.. Content.Reactions.Where(r => r.ReactorId != reactorId)],
        };

        if (Content.Reactions.Length == length)
        {
            return;
        }

        Update(resourceUpdatedAt);
    }

    public MessageRoot Update(Action<MessageRoot> updater)
    {
        updater(this);

        return this;
    }
}
