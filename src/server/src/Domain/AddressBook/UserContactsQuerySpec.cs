using System.Linq.Expressions;
using MessageR.Server.Core;
using MessageR.Server.Core.PersistenceModels;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.AddressBook;

public class UserContactsQuerySpec : IQuerySpecification<Account, UserContactReadModel>
{
    public Expression<Func<Account, bool>> Predicate => field ??= _ => true;

    public Expression<Func<Account, UserContactReadModel>> Projection =>
        field ??= e => new UserContactReadModel(
            UserContactId.Create(e.PublicId),
            DisplayName.CreateValue(e.DisplayName!),
            Email.CreateValue(e.User!.Email!)
        );
}
