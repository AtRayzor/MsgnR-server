using MessageR.Server.Core;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct PublicAccountId(Guid Value) : ITypeSafeId<Guid>;
