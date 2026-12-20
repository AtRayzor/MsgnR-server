using System.Text.RegularExpressions;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;

namespace MessengeR.Server.Services.Account;

/// <summary>
/// Configuration values used for issuing and validating JSON Web Tokens (JWT).
/// </summary>
public sealed record JwtConfig
{
    /// <summary>
    /// Initializes a new instance of the <see cref="JwtConfig"/> record.
    /// </summary>
    /// <param name="issuer">The token issuer (iss) value.</param>
    /// <param name="audience">The token audience (aud) value.</param>
    /// <param name="signingKey">The symmetric signing key used to sign tokens.</param>
    /// <param name="expirationOffset">The default token lifetime.</param>
    public JwtConfig(string issuer, string? audience, string signingKey, TimeSpan expirationOffset)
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
    public string? Audience { get; init; }

    /// <summary>
    /// Gets the symmetric signing key used to sign tokens.
    /// </summary>
    public string SigningKey { get; init; }

    /// <summary>
    /// Gets the default token lifetime.
    /// </summary>
    public TimeSpan ExpirationOffset { get; init; }
}
