using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;

namespace MessageR.Server.Domain.Conversation;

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
