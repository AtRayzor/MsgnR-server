using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Media.DTOs;

namespace MessengeR.Server.Services.Contacts.DTOs;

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
