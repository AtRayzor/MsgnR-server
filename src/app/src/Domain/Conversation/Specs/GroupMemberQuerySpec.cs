using System.Linq.Expressions;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.PersistenceModels;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Core.Values.Media;
using MsgnR.Server.Domain.Abstractions.Specs;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.AddressBook;

namespace MsgnR.Server.Domain.Conversation.Specs;

public class GroupMemberQuerySpec
    : IBulkQuerySpecification<
        GroupMemberId,
        AccountConversation,
        GroupMemberReadModel,
        GroupMemberQuerySpec
    >
{
    public static GroupMemberQuerySpec Create(IEnumerable<GroupMemberId> memberIds) =>
        new()
        {
            Predicate = e => memberIds.AsQueryable().Any(id => id.Value == e.AccountResourceId),
        };

    public static GroupMemberQuerySpec Create(UserAccountId accountId, DateTimeOffset afterTime) =>
        new()
        {
            Predicate = e =>
                e.Account!.Id != accountId.Value
                && e.Conversation!.Memberships.Any(m => m.Account!.Id == accountId.Value)
                && (e.CreatedAt > afterTime || e.UpdatedAt > afterTime || e.DeletedAt > afterTime),
        };

    public Expression<Func<AccountConversation, bool>> Predicate { get; private init; } = null!;

    public Expression<Func<AccountConversation, GroupMemberReadModel>> Projection =>
        e => new GroupMemberReadModel(
            GroupMemberId.Create(e.Account!.PublicId),
            AccountResourceId.Create(e.Account.PublicId),
            AddressBookId.Create(e.Account.AddressBookId),
            new Name(e.Account.GivenName!, e.Account.FamilyName!),
            DisplayName.CreateValueOrNull(e.Account!.DisplayName),
            FallbackColor.CreateValue(e.Account.FallbackColor),
            Email.CreateValue(e.Account.User!.Email!),
            e.Account!.ProfilePhoto != null
                ? new GroupMemberAvatarReadModel(
                    GroupMemberAvatarId.Create(e.Account.ProfilePhoto.Id),
                    FileHandle.Create(
                        e.Account.ProfilePhoto.FileName!,
                        e.Account.ProfilePhoto.Extension!
                    ),
                    MediaUrl.CreateValue(e.Account.ProfilePhoto.Url!),
                    AltText.CreateValue(e.Account.ProfilePhoto.AltText!),
                    DescriptionText.CreateValueOrNull(e.Account.ProfilePhoto.Description)
                )
                : null,
            e.Account.PhoneNumber != null ? new PhoneNumber(e.Account.PhoneNumber) : null
        );
}
