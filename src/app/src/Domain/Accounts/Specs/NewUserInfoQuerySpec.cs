using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Domain.AddressBook;

namespace MsgnR.Server.Domain.Accounts.Specs;

public class NewUserInfoQuerySpec : IQuerySpecification<Account, UserInfoReadModel>
{
    public static NewUserInfoQuerySpec Create(UserAccountId accountId) =>
        new() { Predicate = e => e.Id == accountId.Value };

    public Expression<Func<Account, bool>> Predicate { get; private init; } = null!;

    public Expression<Func<Account, UserInfoReadModel>> Projection =>
        field ??=
            (Expression<Func<Account, UserInfoReadModel>>)(
                e => new UserInfoReadModel(
                    UserAccountId.Create(e.Id),
                    AccountResourceId.Create(e.PublicId),
                    AddressBookId.Create(e.AddressBookId),
                    UserProfileId.CreateOrNull(e.ProfileId),
                    FallbackColor.CreateValue(e.FallbackColor),
                    Email.CreateValue(e.User!.Email!),
                    e.GivenName != null && e.FamilyName != null
                        ? Name.Create(e.GivenName!, e.FamilyName!)
                        : null,
                    DisplayName.CreateValueOrNull(e.DisplayName),
                    e.PhoneNumber != null ? PhoneNumber.Create(e.PhoneNumber) : null,
                    e.Birthdate != null ? new Birthdate(e.Birthdate.Value) : null,
                    e.ProfilePhoto != null
                        ? new UserAvatarReadModel(
                            UserAvatarId.Create(e.ProfilePhoto.Id),
                            FileHandle.Create(e.ProfilePhoto!.FileName!, e.ProfilePhoto.Extension!),
                            MediaUrl.CreateValue(e.ProfilePhoto.Url!),
                            AltText.CreateValue(e.ProfilePhoto.AltText!),
                            DescriptionText.CreateValueOrNull(e.ProfilePhoto.Description)
                        )
                        : null,
                    e.CreatedAt,
                    e.ActivatedAt,
                    e.SuspendedAt,
                    e.User!.EmailConfirmed,
                    e.User.EmailModified
                )
            );
}
