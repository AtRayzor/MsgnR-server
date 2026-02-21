namespace MessageR.Server.Api.Models.Accounts;

public sealed record SignInEndpointRequestModel(
    RefreshTokenReturnMethod RefreshTokenReturnMethod,
    AuthStage Stage,
    string? Email = null,
    string? Password = null
);
