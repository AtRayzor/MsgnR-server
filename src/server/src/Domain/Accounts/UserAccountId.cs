using MessageR.Server.Core;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct UserAccountId(Guid Value) : ITypeSafeId<Guid>;
