using MessageR.Server.Core;

namespace MessageR.Server.Domain.Messages;

public readonly record struct CommentParentId(Guid Value) : ITypeSafeId<Guid>;

