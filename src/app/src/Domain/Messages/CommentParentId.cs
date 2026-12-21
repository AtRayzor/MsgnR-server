using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Messages;

public readonly record struct CommentParentId(Guid Value) : ITypeSafeId<Guid>;
