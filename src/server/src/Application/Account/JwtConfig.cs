using System.Text.RegularExpressions;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;

namespace MessengeR.Server.Services.Account;

/// <summary>
/// Configuration values used for issuing and validating JSON Web Tokens (JWT).
/// </summary>
public sealed partial record JwtConfig
{
    /// <summary>
    /// Initializes a new instance of the <see cref="JwtConfig"/> record.
    /// </summary>
    /// <param name="issuer">The token issuer (iss) value.</param>
    /// <param name="audience">The token audience (aud) value.</param>
    /// <param name="signingKey">The symmetric signing key used to sign tokens.</param>
    /// <param name="expirationOffset">The default token lifetime.</param>
    public JwtConfig(string issuer, string audience, string signingKey, TimeSpan expirationOffset)
    {
        Issuer = issuer;
        Audience = audience;
        SigningKey = signingKey;
        ExpirationOffset = expirationOffset;
    }

    /// <summary>
    /// Gets the token issuer (iss) value.
    /// </summary>
    public string Issuer { get; init; }

    /// <summary>
    /// Gets the token audience (aud) value.
    /// </summary>
    public string Audience { get; init; }

    /// <summary>
    /// Gets the symmetric signing key used to sign tokens.
    /// </summary>
    public string SigningKey { get; init; }

    /// <summary>
    /// Gets the default token lifetime.
    /// </summary>
    public TimeSpan ExpirationOffset { get; init; }

    /// <summary>
    /// Creates a <see cref="JwtConfig"/> from the application configuration (e.g., appsettings).
    /// </summary>
    /// <param name="config">The configuration root to read values from.</param>
    /// <returns>A populated <see cref="JwtConfig"/> instance.</returns>
    /// <exception cref="ArgumentException">Thrown when the configuration section cannot be bound.</exception>
    /// <exception cref="InvalidOperationException">Thrown when the expiration offset value is not in a supported format.</exception>
    public static JwtConfig FromConfiguration(IConfiguration config)
    {
        if (config.GetSection("Jwt").Get<JwtConfigSection>() is not { } configSection)
        {
            throw new ArgumentException();
        }

        var offset = OffsetParser.Parse(configSection.ExpirationOffset);

        return new JwtConfig(
            configSection.Issuer,
            configSection.Audience,
            configSection.SigningKey,
            offset
        );
    }

    /// <summary>
    /// Creates a <see cref="JwtConfig"/> using services from the given provider.
    /// </summary>
    /// <param name="serviceProvider">The DI service provider.</param>
    /// <returns>A populated <see cref="JwtConfig"/> instance.</returns>
    public static JwtConfig Register(IServiceProvider serviceProvider)
    {
        var config = serviceProvider.GetRequiredService<IConfiguration>();

        return FromConfiguration(config);
    }

    private static partial class RegexDefinitions
    {
        [GeneratedRegex(
            @"^\s*(?<value>\d+)\s*(?<unit>day|days|hr|hour|hours|min|minute|minutes)\s*$",
            RegexOptions.Singleline
        )]
        public static partial Regex ExpirationRegex { get; }
    }
}
