using MessageR.Server.Core;
using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Accounts;

public readonly record struct UserCredentialsId(Guid Value) : ITypeSafeId<Guid>;

public sealed record UserCredentials(
    UserCredentialsId Id,
    UserRole[] Roles,
    Email Email,
    AccountStatus Status = AccountStatus.Created,
    EmailStatus EmailStatus = EmailStatus.Unverified
) : IEntity<UserCredentialsId>;
