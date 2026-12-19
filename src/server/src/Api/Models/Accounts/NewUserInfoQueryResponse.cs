using MessageR.Server.Core.Accounts;

namespace MessageR.Server.Api.Models.Accounts;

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
