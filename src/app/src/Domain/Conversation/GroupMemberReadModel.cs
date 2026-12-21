using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Abstractions;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.AddressBook;

namespace MsgnR.Server.Domain.Conversation;

public sealed record GroupMemberReadModel(
    GroupMemberId Id,
    AccountResourceId ResourceId,
    AddressBookId AddressBookId,
    Name Name,
    DisplayName DisplayName,
    FallbackColor FallbackColor,
    Email Email,
    GroupMemberAvatarReadModel? AvatarPhoto,
    PhoneNumber? PhoneNumber
) : BulkQueryReadModel, IBulkQueryReadModel<GroupMemberId>;
