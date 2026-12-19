using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;
using JsonContent = MessageR.Server.Core.Values.JsonContent;

namespace MessageR.Server.Domain.Accounts.Specs;

public class AccountPreferencesQuerySpec(UserAccountId accountId)
    : IQuerySpecification<Account, AccountPreferencesReadModel>
{
    public Expression<Func<Account, bool>> Predicate => field ??= e => e.Id == accountId.Value;

    public Expression<Func<Account, AccountPreferencesReadModel>> Projection =>
        field ??= e => new AccountPreferencesReadModel(
            Id: AccountResourceId.Create(e.PublicId),
            Content: JsonContent.CreateValue(e.Preferrences!)
        );
}
