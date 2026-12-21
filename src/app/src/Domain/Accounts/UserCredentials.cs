using MsgnR.Server.Core.Accounts;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;

namespace MsgnR.Server.Domain.Accounts;

public readonly record struct UserCredentialsId(Guid Value) : ITypeSafeId<Guid>;

public sealed record UserCredentials(
    UserCredentialsId Id,
    UserRole[] Roles,
    Email Email,
    AccountStatus Status = AccountStatus.Created,
    EmailStatus EmailStatus = EmailStatus.Unverified
) : IEntity<UserCredentialsId>;
