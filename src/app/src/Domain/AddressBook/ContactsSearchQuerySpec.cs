using System.Linq.Expressions;
using LinqKit;
using Microsoft.EntityFrameworkCore;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.AddressBook;

public class ContactsSearchQuerySpec(Expression<Func<Account, bool>> predicate)
    : IQuerySpecification<Account, UserContactReadModel>
{
    public Expression<Func<Account, bool>> Predicate => predicate;

    public Expression<Func<Account, UserContactReadModel>> Projection =>
        field ??= e => new UserContactReadModel(
            UserContactId.Create(e.PublicId),
            AccountResourceId.Create(e.PublicId),
            AddressBookId.Create(e.Id),
            Name.Create(e.GivenName!, e.FamilyName!),
            DisplayName.CreateValue(e.DisplayName!),
            Email.CreateValue(e.User!.Email!),
            FallbackColor.CreateValue(e.FallbackColor),
            e.ProfilePhoto != null
                ? new ContactAvatarReadModel(
                    ContactAvatarId.Create(e.Id),
                    FileHandle.Create(e.ProfilePhoto.FileName!, e.ProfilePhoto.Extension!),
                    MediaUrl.CreateValue(e.ProfilePhoto.Url!),
                    AltText.CreateValue(e.ProfilePhoto.AltText!),
                    DescriptionText.CreateValue(e.ProfilePhoto.Description!)
                )
                : null,
            PhoneNumber.Create(e.PhoneNumber!)
        );

    public static ContactsSearchQuerySpec CreateSpec(
        UserAccountId accountId,
        SearchText searchText,
        IEnumerable<SearchType> searchTypes
    )
    {
        Expression<Func<Account, bool>> basePredicate = e =>
            e.Id != accountId.Value
            && e.User!.EmailConfirmed
            && !e.User!.EmailModified
            && e.ActivatedAt != null
            && e.SuspendedAt == null;

        var queryPredicate = BuildQueryPredicate(searchText, searchTypes);

        return new ContactsSearchQuerySpec(basePredicate & queryPredicate);
    }

    private static Expression<Func<Account, bool>> BuildQueryPredicate(
        SearchText searchText,
        IEnumerable<SearchType> searchTypes
    )
    {
        if (searchText.IsEmpty)
        {
            return _ => true;
        }

        var builder = PredicateBuilder.New<Account>(false);

        foreach (var type in searchTypes.Distinct())
        {
            switch (type)
            {
                case SearchType.Email:
                    builder.Or(e =>
                        EF.Functions.Like(
                            e.User!.Email!.ToLower(),
                            $"%{searchText.Value.ToLower()}%"
                        )
                    );
                    break;
                case SearchType.Phone:
                    builder.Or(e => EF.Functions.Like(e.PhoneNumber, searchText.Value));
                    break;
                case SearchType.Name:
                    builder.Or(e =>
                        EF.Functions.Like(e.GivenName!.ToLower(), $"{searchText.Value.ToLower()}%")
                    );
                    builder.Or(e =>
                        EF.Functions.Like(e.FamilyName!.ToLower(), $"{searchText.Value.ToLower()}%")
                    );
                    break;
            }
        }

        return builder;
    }
}
