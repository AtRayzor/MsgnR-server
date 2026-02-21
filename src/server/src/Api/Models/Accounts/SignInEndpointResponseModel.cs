namespace MessageR.Server.Api.Models.Accounts;

public sealed record SignInEndpointResponseModel(
    string Email,
    string AccessToken,
    string Status,
    string EmailStatus,
    string? DisplayName,
    string? RefreshToken = null
);
