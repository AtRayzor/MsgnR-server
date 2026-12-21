using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions.Specs;
using JsonContent = MsgnR.Server.Core.Values.JsonContent;

namespace MsgnR.Server.Domain.Accounts.Specs;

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
