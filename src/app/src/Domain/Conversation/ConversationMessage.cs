using System.Collections.Immutable;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Messages;

namespace MsgnR.Server.Domain.Conversation;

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
