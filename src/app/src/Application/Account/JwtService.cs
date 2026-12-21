using System.Diagnostics.CodeAnalysis;
using System.Security.Claims;
using System.Text;
using Microsoft.Extensions.Logging;
using Microsoft.IdentityModel.JsonWebTokens;
using Microsoft.IdentityModel.Tokens;
using MsgnR.Server.Core.Ids;
using MsgnR.Server.Core.Utils;
using MsgnR.Server.Core.Values;
using MsgnR.Server.Domain.Accounts;
using MsgnR.Server.Domain.Installation;
using JwtRegisteredClaimNames = System.IdentityModel.Tokens.Jwt.JwtRegisteredClaimNames;
using SecurityToken = MsgnR.Server.Core.Values.SecurityToken;

namespace MsgnR.Server.Services.Account;

/// <summary>
/// Generates JSON Web Tokens (JWTs) for authenticated organization and employee accounts.
/// </summary>
public sealed class JwtService(JwtConfigFactory configFactory, ILogger<JwtService> logger)
{
    /// <summary>
    /// Generates a JWT for the specified organization account.
    /// </summary>
    /// <param name="account">The user account to generate a token for.</param>
    /// <param name="installationClientId">The id for the requesting app installation.</param>
    /// <returns>A signed JWT string.</returns>
    public (SecurityToken, IsoTimestamp) GenerateUserAccessToken(
        UserAccount account,
        AppInstallationClientId installationClientId
    )
    {
        var config = configFactory.GetConfig("Access");

        logger.LogInformation(
            "Generating organization JWT for AccountId={AccountId}" + " UserId={UserId}",
            account.Id,
            account.Credentials.Id.Value
        );

        List<Claim?> claims =
        [
            new(JwtRegisteredClaimNames.Sub, account.Id.ToBase64()),
            new(JwtRegisteredClaimNames.Jti, Guid.NewGuid().ToBase64()),
            new(MessageRClaimTypes.ReferenceId, account.ResourceId.ToBase64()),
            installationClientId is { Value: { } clientId }
                ? new Claim(MessageRClaimTypes.InstallationId, clientId)
                : null,
        ];

        var expiresAt = DateTime.UtcNow + config.ExpirationOffset;
        var descriptor = new SecurityTokenDescriptor
        {
            Issuer = config.Issuer,
            Audience = config.Audience,
            Expires = expiresAt,
            Subject = new ClaimsIdentity(claims.OfType<Claim>()),
            SigningCredentials = GetSigningCredentials(config.SigningKey),
        };

        var handler = new JsonWebTokenHandler();
        var token = handler.CreateToken(descriptor);

        logger.LogInformation("Generated organization JWT for AccountId={AccountId}", account.Id);
        return (SecurityToken.CreateValue(token), IsoTimestamp.FromDateTime(expiresAt));
    }

    public async Task<(
        UserAccountId AccountId,
        UserSecurityTokenId TokenId
    )?> TryReadRefreshTokenAsync(SecurityToken refreshToken)
    {
        var config = configFactory.GetConfig("Refresh");
        var handler = new JsonWebTokenHandler();

        var validationParameters = new TokenValidationParameters
        {
            ValidIssuer = config.Issuer,
            ValidAudience = config.Audience,
            ValidAlgorithms = [SecurityAlgorithms.HmacSha256],
            IssuerSigningKey = GetSymmetricSigningKey(config.SigningKey),
            ValidateIssuer = false,
            ValidateAudience = false,
        };
        return
            await handler.ValidateTokenAsync(refreshToken.Value, validationParameters)
                is { IsValid: true, Claims: { Count: > 0 } claims }
            && TryGetClaim(claims, JwtRegisteredClaimNames.Sub, out var subject)
            && TryGetClaim(claims, JwtRegisteredClaimNames.Jti, out var jti)
            ? (UserAccountId.FromBase64(subject), UserSecurityTokenId.FromBase64(jti))
            : null;
    }

    public async Task RevokeRefreshTokenAsync(UserAccount userAccount)
    {
        userAccount.RevokeCurrentRefreshToken();
    }

    public void GenerateRefreshToken(UserAccount userAccount)
    {
        var config = configFactory.GetConfig("Refresh");
        var tokenId = UserSecurityTokenId.New();
        var issuedAt = DateTime.UtcNow;
        var expiresAt = issuedAt + config.ExpirationOffset;

        List<Claim> claims =
        [
            new(JwtRegisteredClaimNames.Sub, userAccount.Id.Value.ToBase64()),
            new(JwtRegisteredClaimNames.Jti, tokenId.ToBase64()),
            new(MessageRClaimTypes.ReferenceId, userAccount.ResourceId.ToBase64()),
        ];
        var descriptor = new SecurityTokenDescriptor
        {
            Issuer = config.Issuer,
            Audience = config.Audience,
            IssuedAt = issuedAt,
            Expires = expiresAt,
            Subject = new ClaimsIdentity(claims),
            SigningCredentials = GetSigningCredentials(config.SigningKey),
        };
        var handler = new JsonWebTokenHandler();
        var token = handler.CreateToken(descriptor);
        userAccount.SetRefreshToken(tokenId, token, expiresAt, issuedAt);
    }

    private static bool TryGetClaim(
        IDictionary<string, object> claims,
        string name,
        [MaybeNullWhen(returnValue: false)] out string value
    )
    {
        value =
            claims.TryGetValue(name, out var claimObj) && claimObj is string claimValue
                ? claimValue
                : null;

        return value is not null;
    }

    public (SecurityToken, IsoTimestamp) GenerateShortLivedAccessToken(
        Email email,
        AppInstallationClientId installationClientId
    )
    {
        var config = configFactory.GetConfig("ShortLived");
        var issuedAt = DateTime.UtcNow;
        var expiresAt = issuedAt + config.ExpirationOffset;

        List<Claim> claims =
        [
            new(JwtRegisteredClaimNames.Email, email.Value),
            new(JwtRegisteredClaimNames.Jti, Guid.NewGuid().ToBase64()),
            new(MessageRClaimTypes.InstallationId, installationClientId.Value),
        ];

        var descriptor = new SecurityTokenDescriptor
        {
            Issuer = config.Issuer,
            Audience = config.Audience,
            Expires = expiresAt,
            IssuedAt = issuedAt,
            Subject = new ClaimsIdentity(claims),
            SigningCredentials = GetSigningCredentials(config.SigningKey),
        };

        var handler = new JsonWebTokenHandler();
        var token = handler.CreateToken(descriptor);

        return (SecurityToken.CreateValue(token), IsoTimestamp.FromDateTime(expiresAt));
    }

    /// <summary>
    /// Creates signing credentials using the configured symmetric key.
    /// </summary>
    /// <param name="signingKey">The symmetric signing key.</param>
    /// <returns>The signing credentials using HMAC-SHA256.</returns>
    public static SigningCredentials GetSigningCredentials(string signingKey)
    {
        return new SigningCredentials(
            GetSymmetricSigningKey(signingKey),
            SecurityAlgorithms.HmacSha256
        );
    }

    private static SymmetricSecurityKey GetSymmetricSigningKey(string signingKey)
    {
        var keyBytes = Encoding.UTF8.GetBytes(signingKey);
        return new SymmetricSecurityKey(keyBytes);
    }
}
