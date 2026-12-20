using MessageR.Server.Core;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct GroupMemberId(Guid Value) : ITypeSafeId<Guid>;
