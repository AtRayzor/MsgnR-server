using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Accounts;

public readonly record struct UserSecurityTokenId(Guid Value) : ITypeSafeId<Guid>;
