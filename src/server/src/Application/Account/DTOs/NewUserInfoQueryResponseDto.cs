using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;
using MessageR.Server.Domain.AddressBook;
using MessengeR.Server.Services.Media.DTOs;

namespace MessengeR.Server.Services.Account.DTOs;

public sealed record NewUserInfoQueryResponseDto(
    UserAccountId AccountId,
    AccountResourceId ResourceId,
    AddressBookId AddressBookId,
    UserProfileId? ProfileId,
    FallbackColor FallbackColor,
    Email Email,
    Name? Name,
    DisplayName? DisplayName,
    PhoneNumber? PhoneNumber,
    Birthdate? Birthdate,
    AccountStatus AccountStatus,
    EmailStatus EmailStatus,
    ImageQueryResponseDto<UserAvatarId>? AvatarPhoto,
    DateTimeOffset CreatedAt
);
