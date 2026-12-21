using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Accounts;

public readonly record struct PublicAccountId(Guid Value) : ITypeSafeId<Guid>;
