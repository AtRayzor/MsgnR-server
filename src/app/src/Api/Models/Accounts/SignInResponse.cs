using MessageR.Server.Core.Accounts;

namespace MessageR.Server.Api.Models.Accounts;

public sealed record SignInResponse(string AccessToken, string RefreshToken);
