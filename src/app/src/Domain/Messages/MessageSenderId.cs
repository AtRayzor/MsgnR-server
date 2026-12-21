using MsgnR.Server.Core.Ids;
using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Domain.Messages;

public readonly record struct MessageSenderId(Guid Value) : ITypeSafeId<Guid>
{
    public GroupMemberId GroupMemberId => GroupMemberId.Create(Value);
}
