using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Services.Media.DTOs;

namespace MsgnR.Server.Services.Conversations.DTOs;

public sealed record GroupMemberQueryResponseDto(
    GroupMemberId Id,
    AccountResourceId ResourceId,
    AddressBookId AddressBookId,
    Name Name,
    DisplayName DisplayName,
    FallbackColor FallbackColor,
    Email Email,
    ImageQueryResponseDto<GroupMemberAvatarId>? AvatarImage,
    PhoneNumber? PhoneNumber
);
