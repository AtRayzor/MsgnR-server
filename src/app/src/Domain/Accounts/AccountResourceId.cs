using MessageR.Server.Core;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct AccountResourceId(Guid Value) : ITypeSafeId<Guid> { }
