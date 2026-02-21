using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Accounts;

public sealed partial record RefreshTokensEndpointRequestModel(
    RefreshTokenReturnMethod RefreshTokenReturnMethod,
    string RefreshToken
);

public sealed record RefreshTokensEndpointResponseModel(
    string AccessToken,
    string? RefreshToken = null
);
