using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Accounts.Specs;

public class UserInfoQuerySpec : IQuerySpecification<Account, UserInfoReadModel>
{
    public static UserInfoQuerySpec Create(UserAccountId accountId) =>
        new() { Predicate = e => e.Id == accountId.Value };

    public Expression<Func<Account, bool>> Predicate { get; private init; } = null!;

    public Expression<Func<Account, UserInfoReadModel>> Projection =>
        field ??=
            (Expression<Func<Account, UserInfoReadModel>>)(
                e => new UserInfoReadModel(
                    UserAccountId.Create(e.Id),
                    AccountResourceId.Create(e.PublicId),
                    UserProfileId.CreateOrNull(e.ProfileId),
                    Email.CreateValue(e.User!.Email!),
                    DisplayName.CreateValueOrNull(e.DisplayName),
                    e.ActivatedAt,
                    e.SuspendedAt,
                    e.User!.EmailConfirmed,
                    e.User.EmailModified
                )
            );
}

public sealed record UserInfoReadModel(
    UserAccountId Id,
    AccountResourceId ResourceId,
    UserProfileId? ProfileId,
    Email Email,
    DisplayName? DisplayName,
    DateTimeOffset? AccountActivatedAt,
    DateTimeOffset? AccountSuspendedAt,
    bool EmailConfirmed,
    bool EmailModified
) : IReadModel<UserAccountId>;
