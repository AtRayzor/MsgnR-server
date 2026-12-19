using MessageR.Server.Core.Accounts;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Accounts;

namespace MessengeR.Server.Services.Account.DTOs;

public closed record SignInResponseDto
{
    public sealed record IdentityResult : SignInResponseDto
    {
        public static IdentityResult Instance => field ??= new();
    }

    public sealed record CredentialsResult(
        SecurityToken AccessToken,
        SecurityToken RefreshToken
    ) : SignInResponseDto;
}