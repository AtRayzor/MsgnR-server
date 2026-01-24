using Microsoft.Extensions.Configuration;

namespace MessengeR.Server.Services.Account;

internal sealed record SignInLockoutConfigSection(
    int MaxAttempts = 5,
    string ExpirationOffset = "15 min"
);

internal sealed record SignInLockoutOptions(int MaxAttempts, TimeSpan ExpirationOffset)
{
    public static SignInLockoutOptions FromConfig(IConfiguration config)
    {
        var configSection =
            config.GetSection("SignInLockout").Get<SignInLockoutConfigSection>()
            ?? new SignInLockoutConfigSection();
        var expirationOffset = OffsetParser.Parse(configSection.ExpirationOffset);

        return new SignInLockoutOptions(configSection.MaxAttempts, expirationOffset);
    }
}
