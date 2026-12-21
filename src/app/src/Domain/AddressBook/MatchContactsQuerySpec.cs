using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.AddressBook;

public class MatchContactsQuerySpec : IQuerySpecification<Account, UserContactReadModel>
{
    public static MatchContactsQuerySpec Create(
        IEnumerable<Email> emails,
        IEnumerable<PhoneNumber> phoneNumbers
    )
    {
        var emailValues = emails.Select(e => e.Value);
        var phoneNumberValues = phoneNumbers.Select(e => e.Normalized);

        return new MatchContactsQuerySpec
        {
            Predicate = e =>
                emailValues.AsQueryable().Contains(e.User!.Email)
                || phoneNumberValues.AsQueryable().Contains(e.PhoneNumber),
        };
    }

    public Expression<Func<Account, bool>> Predicate { get; private init; } = null!;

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
}
