using MessageR.Server.Core;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct GroupId(Guid Value) : ITypeSafeId<Guid>;
