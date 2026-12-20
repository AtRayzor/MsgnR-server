using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Media.DTOs;

namespace MessengeR.Server.Services.Conversations.DTOs;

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
