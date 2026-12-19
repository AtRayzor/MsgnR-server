using MessageR.Server.Core.Accounts;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record RefreshTokensResponse(
    string AccessToken,
    string RefreshToken
);
