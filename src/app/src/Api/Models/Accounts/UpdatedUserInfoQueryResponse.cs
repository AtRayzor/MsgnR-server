using MsgnR.Server.Core.Accounts;

namespace MsgnR.Server.Api.Models.Accounts;

public sealed record UpdatedUserInfoQueryResponse(
    string ResourceId,
    string Email,
    string GivenName,
    string FamilyName,
    string DisplayName,
    string PhoneNumber,
    long UpdatedAt,
    AccountStatus AccountStatus,
    EmailStatus EmailStatus
);
