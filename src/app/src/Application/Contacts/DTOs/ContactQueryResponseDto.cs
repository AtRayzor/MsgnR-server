using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Services.Media.DTOs;

namespace MsgnR.Server.Services.Contacts.DTOs;

public record ContactQueryResponseDto(
    UserContactId Id,
    AccountResourceId ResourceId,
    AddressBookId AddressBookId,
    Name Name,
    DisplayName DisplayName,
    Email Email,
    FallbackColor FallbackColor,
    ImageQueryResponseDto<ContactAvatarId>? AvatarImage,
    PhoneNumber PhoneNumber
);
