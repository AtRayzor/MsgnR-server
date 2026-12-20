using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Accounts;

public sealed record UserSecurityToken(
    UserSecurityTokenId Id,
    SecurityToken Token,
    DateTime Expiration,
    DateTime Issued,
    bool WasUsed = false,
    bool IsRevoked = false
)
{
    public bool IsExpired => DateTime.UtcNow > Expiration;
}
