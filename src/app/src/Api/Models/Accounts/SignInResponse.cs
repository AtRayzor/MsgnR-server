namespace MsgnR.Server.Api.Models.Accounts;

public sealed record SignInResponse(string AccessToken, string RefreshToken);
