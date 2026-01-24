namespace MessageR.Server.Core.PersistenceModels;

public class RefreshToken
{
    public Guid Id { get; set; }

    public Guid AccountId { get; set; }

    public virtual Account? Account { get; set; }

    public required string Token { get; set; }

    public DateTime IssuedAt { get; set; }

    public DateTime ExpiresAt { get; set; }

    public DateTime? RevokedAt { get; set; }

    public DateTime? UsedAt { get; set; }
}
