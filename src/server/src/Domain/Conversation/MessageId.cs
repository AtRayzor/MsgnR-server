using MessageR.Server.Core;

namespace MessageR.Server.Domain.Conversation;

public readonly record struct MessageId(Guid Value) : ITypeSafeId<Guid>;
