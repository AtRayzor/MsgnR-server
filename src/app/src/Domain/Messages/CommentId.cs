using MessageR.Server.Core;

namespace MessageR.Server.Domain.Messages;

public readonly record struct CommentId(Guid Value) : ITypeSafeId<Guid>;
