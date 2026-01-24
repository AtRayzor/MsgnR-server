using MessageR.Server.Core;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct AccountUserId(Guid Value) : ITypeSafeId<Guid>;
