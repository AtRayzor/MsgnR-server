using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Conversation;

public readonly record struct GroupMemberId(Guid Value) : ITypeSafeId<Guid>;
