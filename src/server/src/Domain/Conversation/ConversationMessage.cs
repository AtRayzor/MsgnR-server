using System.Collections.Immutable;
using MessageR.Server.Core;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Messages;

namespace MessageR.Server.Domain.Conversation;


public abstract record ConversationMessageBase(
    ConversationMessageId Id,
    IdempotencyId IdempotencyId,
    MessageSenderId SenderId,
    MessageContent Content,
    CommentParentId? ParentId,
    ImmutableArray<GroupMemberId> HideFromMembers
) : IEntity<ConversationMessageId>;

public sealed record ConversationMessage(
    ConversationMessageId Id,
    IdempotencyId IdempotencyId,
    MessageSenderId SenderId,
    MessageContent Content,
    ImmutableArray<GroupMemberId> HideFromMembers
) : ConversationMessageBase(Id, IdempotencyId, SenderId, Content, null, HideFromMembers);

public sealed record ConversationCommentMessage(
    ConversationMessageId Id,
    IdempotencyId IdempotencyId,
    MessageSenderId SenderId,
    MessageContent Content,
    CommentParentId ParentId,
    ImmutableArray<GroupMemberId> HideFromMembers
) : ConversationMessageBase(Id, IdempotencyId, SenderId, Content, ParentId, HideFromMembers)
{
    public new CommentParentId ParentId { get; } = ParentId;
}
