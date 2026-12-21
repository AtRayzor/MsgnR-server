using MsgnR.Server.Core.Accounts;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.AddressBook;
using MsgnR.Server.Services.Media.DTOs;

namespace MsgnR.Server.Services.Account.DTOs;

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
