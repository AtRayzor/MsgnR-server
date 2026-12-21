using MsgnR.Server.Core.Ids;

namespace MsgnR.Server.Domain.Accounts;

public readonly record struct UserProfileId(Guid Value) : ITypeSafeId<Guid>;
