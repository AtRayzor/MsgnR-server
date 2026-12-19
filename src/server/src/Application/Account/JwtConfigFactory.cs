using Microsoft.Extensions.Configuration;

namespace MessengeR.Server.Services.Account;

public class JwtConfigFactory(IConfiguration config)
{
    private IConfigurationSection JwtSection => field ??= config.GetSection("Jwt");

    private JwtConfigSection? DefaultSection =>
        field ??= JwtSection.GetSection("Default").Get<JwtConfigSection>();

    private Dictionary<string, JwtConfig> Cached => field ??= [];

    public JwtConfig GetConfig(string key)
    {
        if (Cached.GetValueOrDefault(key) is { } cachedConfig)
        {
            return cachedConfig;
        }

        if (
            GetSectionOrDefault(key)
            is not {
                Issuer: { } issuer,
                Audience: var audience,
                SigningKey: { } signingKey,
                ExpirationOffset: { } expirationOffset
            }
        )
        {
            throw new InvalidOperationException(
                $"No configuration was found for the requested key,"
                    + $" '{key}', or the configuration was invalid."
            );
        }

        return new JwtConfig(issuer, audience, signingKey, OffsetParser.Parse(expirationOffset));
    }

    private JwtConfigSection GetSectionOrDefault(string key)
    {
        var section = JwtSection.GetSection(key).Get<JwtConfigSection>();

        return new JwtConfigSection(
            section?.Issuer ?? DefaultSection?.Issuer,
            section?.Audience ?? DefaultSection?.Audience,
            section?.SigningKey ?? DefaultSection?.SigningKey,
            section?.ExpirationOffset ?? DefaultSection?.ExpirationOffset
        );
    }
}
