using MessageR.Server.Core;
using MessageR.Server.Domain.Conversation;

namespace MessageR.Server.Domain.Messages;

public readonly record struct MessageSenderId(Guid Value) : ITypeSafeId<Guid>
{
    public GroupMemberId GroupMemberId => GroupMemberId.Create(Value);
}
