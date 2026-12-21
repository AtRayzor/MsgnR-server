using MsgnR.Server.Core.Values;

namespace MsgnR.Server.Services.Account.DTOs;

public closed record SignInResponseDto
{
    public sealed record IdentityResult : SignInResponseDto
    {
        public static IdentityResult Instance => field ??= new();
    }

    public sealed record CredentialsResult(SecurityToken AccessToken, SecurityToken RefreshToken)
        : SignInResponseDto;
}
