using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Accounts;

public readonly record struct AccountResourceId(Guid Value) : ITypeSafeId<Guid> { }
