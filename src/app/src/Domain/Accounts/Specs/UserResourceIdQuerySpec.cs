using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Abstractions.Specs;

namespace MsgnR.Server.Domain.Accounts.Specs;

public sealed record UserResourceIdReadModel(UserAccountId Id, AccountResourceId ResourceId)
    : IReadModel<UserAccountId>;

public class UserResourceIdQuerySpec : IQuerySpecification<Account, UserResourceIdReadModel>
{
    public static UserResourceIdQuerySpec Create(string id) => Create(UserAccountId.FromBase64(id));

    public static UserResourceIdQuerySpec Create(UserAccountId id) => Create(id.Value);

    private static UserResourceIdQuerySpec Create(Guid id) => new() { Predicate = e => e.Id == id };

    public Expression<Func<Account, bool>> Predicate { get; private init; } = null!;

    public Expression<Func<Account, UserResourceIdReadModel>> Projection =>
        field ??= e => new UserResourceIdReadModel(
            UserAccountId.Create(e.Id),
            AccountResourceId.Create(e.PublicId)
        );
}
