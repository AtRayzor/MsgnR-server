using MessageR.Server.Core;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct UserProfileId(Guid Value) : ITypeSafeId<Guid>;
