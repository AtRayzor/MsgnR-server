using MessageR.Server.Core;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct MessageSenderId(Guid Value) : ITypeSafeId<Guid>
{
    public GroupMemberId GroupMemberId => GroupMemberId.Create(Value);
}
