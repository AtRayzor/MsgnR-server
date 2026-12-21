using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Messages;

public readonly record struct MessageId(Guid Value) : ITypeSafeId<Guid>;
