namespace MessageR.Server.Core.PersistenceModels;

public class RefreshToken
{
    public Guid Id { get; set; }

    public Guid AccountId { get; set; }

    public virtual Account? Account { get; set; }

    public required string Token { get; set; }

    public DateTimeOffset IssuedAt { get; set; }

    public DateTimeOffset ExpiresAt { get; set; }

    public DateTimeOffset? RevokedAt { get; set; }

    public DateTimeOffset? UsedAt { get; set; }
}
