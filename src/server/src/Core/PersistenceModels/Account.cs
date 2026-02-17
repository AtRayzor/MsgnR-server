namespace MessageR.Server.Core.PersistenceModels;

public class Account : IDataPersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid UserId { get; set; }
    public virtual User? User { get; set; }
    public virtual Image? ProfilePhoto { get; set; }
    public virtual ICollection<RefreshToken> RefreshTokens { get; set; } = [];
    public virtual ICollection<Conversation> Conversations { get; set; } = [];
    public virtual ICollection<Conversation> OwnedConversations { get; set; } = [];
    public Guid PublicId { get; set; }
    public long AccountNumber { get; set; }
    public Guid? ProfileId { get; set; }
    public string? GivenName { get; set; }
    public string? FamilyName { get; set; }
    public string? DisplayName { get; set; }
    public DateOnly? Birthdate { get; set; }
    public string? PhoneCountryCode { get; set; }
    public string? PhoneAreaCode { get; set; }
    public string? SubscriberNumber { get; set; }
    public DateTimeOffset? ActivatedAt { get; set; }
    public DateTimeOffset? SuspendedAt { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
}
