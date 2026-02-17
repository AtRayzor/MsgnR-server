using MessageR.Server.Core.Accounts;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record FetchUserInfoEndpointResponseModel(
    string AccountId,
    string ResourceId,
    string Email,
    string DisplayName,
    AccountStatus AccountStatus,
    EmailStatus EmailStatus
);
