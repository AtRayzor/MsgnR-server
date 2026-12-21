using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Domain.Accounts;

namespace MsgnR.Server.Domain.AddressBook;

public sealed class ContactQuerySpec
    : IQuerySpecification<AccountRelationship, UserContactReadModel>
{
    private ContactQuerySpec() { }

    public static ContactQuerySpec Create(AccountResourceId resourceId, DateTimeOffset afterTime) =>
        new()
        {
            Predicate = e =>
                e.Kind == AccountRelationshipKind.Contact
                && e.Account!.PublicId == resourceId.Value
                && e.ResourceCreatedAt > afterTime,
        };

    public static ContactQuerySpec Create(UserAccountId accountId) =>
        new()
        {
            Predicate = e =>
                e.AccountId == accountId.Value
                && e.Account!.User!.EmailConfirmed
                && !e.Account.User.EmailModified
                && e.Account.ActivatedAt != null
                && e.Account.SuspendedAt == null,
        };

    public static ContactQuerySpec Create(AddressBookId addressBookId, ContactId contactId) =>
        new()
        {
            Predicate = e =>
                e.AddressBookId == addressBookId.Value
                && e.TargetAccount!.PublicId == contactId.Value,
        };

    public Expression<Func<AccountRelationship, bool>> Predicate { get; private init; } =
        _ => false;

    public Expression<Func<AccountRelationship, UserContactReadModel>> Projection =>
        field ??= e => new UserContactReadModel(
            UserContactId.Create(e.TargetAccount!.PublicId),
            AccountResourceId.Create(e.Account!.PublicId),
            AddressBookId.Create(e.Id),
            Name.Create(e.TargetAccount!.GivenName!, e.TargetAccount!.FamilyName!),
            DisplayName.CreateValue(e.TargetAccount.DisplayName!),
            Email.CreateValue(e.TargetAccount.User!.Email!),
            FallbackColor.CreateValue(e.Account.FallbackColor),
            e.TargetAccount!.ProfilePhoto != null
                ? new ContactAvatarReadModel(
                    ContactAvatarId.Create(e.Id),
                    FileHandle.Create(
                        e.TargetAccount.ProfilePhoto.FileName!,
                        e.TargetAccount.ProfilePhoto.Extension!
                    ),
                    MediaUrl.CreateValue(e.TargetAccount.ProfilePhoto.Url!),
                    AltText.CreateValue(e.TargetAccount.ProfilePhoto.AltText!),
                    DescriptionText.CreateValue(e.TargetAccount.ProfilePhoto.Description!)
                )
                : null,
            PhoneNumber.Create(e.Account!.PhoneNumber!)
        );
}
