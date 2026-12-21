using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Conversation;

public readonly record struct GroupId(Guid Value) : ITypeSafeId<Guid>;
