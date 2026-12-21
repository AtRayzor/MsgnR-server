using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions.Specs;

namespace MsgnR.Server.Domain.Accounts.Specs;

public class UpdateUserProfileQuerySpec(UserAccountId accountId)
    : IQuerySpecification<Account, UpdatedUserInfoReadModel>
{
    public Expression<Func<Account, bool>> Predicate =>
        field ??= e => e.Id == accountId.Value && e.ActivatedAt != null;

    public Expression<Func<Account, UpdatedUserInfoReadModel>> Projection =>
        field ??= e => new UpdatedUserInfoReadModel(
            Id: AccountResourceId.Create(e.PublicId),
            Email: Email.CreateValue(e.User!.Email!),
            Name: new Name(e.GivenName!, e.FamilyName!),
            DisplayName: DisplayName.CreateValue(e.DisplayName!),
            PhoneNumber: new PhoneNumber(e.PhoneNumber!),
            AvatarPhoto: new UserAvatarReadModel(
                UserAvatarId.Create(e.ProfilePhoto!.Id),
                FileHandle.Create(e.ProfilePhoto!.FileName!, e.ProfilePhoto!.Extension!),
                MediaUrl.CreateValue(e.ProfilePhoto!.Url!),
                AltText.CreateValue(e.ProfilePhoto!.AltText!),
                DescriptionText.CreateValue(e.ProfilePhoto!.Description!)
            ),
            UpdatedAt: e.UpdatedAt!.Value,
            ActivatedAt: e.ActivatedAt,
            SuspendedAt: e.SuspendedAt,
            EmailConfirmed: e.User!.EmailConfirmed,
            EmailModified: e.User.EmailModified
        );
}
