namespace MessengeR.Server.Services.Account;

public sealed record JwtConfigSection(
    string? Issuer,
    string? Audience,
    string? SigningKey,
    string? ExpirationOffset
);
