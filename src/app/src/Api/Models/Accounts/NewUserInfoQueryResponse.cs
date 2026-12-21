using MsgnR.Server.Api.Models.Media;
using MsgnR.Server.Core.Accounts;

namespace MsgnR.Server.Api.Models.Accounts;

public sealed record NewUserInfoQueryResponse(
    string AccountId,
    string ResourceId,
    string AddressBookId,
    string? ProfileId,
    string Email,
    string FallbackColor,
    string? GivenName,
    string? FamilyName,
    string? DisplayName,
    string? PhoneNumber,
    string? Birthdate,
    AccountStatus AccountStatus,
    EmailStatus EmailStatus,
    ImageQueryResponse? AvatarPhoto,
    long CreatedAt
);
