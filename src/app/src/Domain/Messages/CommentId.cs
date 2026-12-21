using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Messages;

public readonly record struct CommentId(Guid Value) : ITypeSafeId<Guid>;
