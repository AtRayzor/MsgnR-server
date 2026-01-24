using MessageR.Server.Core;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct UserSecurityTokenId(Guid Value) : ITypeSafeId<Guid>;