using MessageR.Server.Core;

namespace MessageR.Server.Domain.Messages;

public readonly record struct MessageId(Guid Value) : ITypeSafeId<Guid>;
