using MessageR.Server.Core.PersistenceModels.Facets;

namespace MessageR.Server.Core.PersistenceModels;

public class Account : ISyncablePersistenceModel<Guid>, IMutableAccountStatusFacet
{
    public Guid Id { get; set; }
    public Guid UserId { get; set; }
    public virtual User? User { get; set; }
    public virtual Image? ProfilePhoto { get; set; }
    public virtual ICollection<RefreshToken> RefreshTokens { get; set; } = [];
    public virtual ICollection<Conversation> Conversations { get; set; } = [];

    public virtual ICollection<AccountConversation> Memberships { get; set; } = [];

    public virtual ICollection<AccountRelationship> AccountRelationships { get; set; } = [];

    public virtual ICollection<RegisteredInstallation> RegisteredInstallations { get; set; } = [];

    public virtual ICollection<Reaction> MessageReactions { get; set; } = [];
    public Guid PublicId { get; set; }
    public Guid AddressBookId { get; set; }
    public long AccountNumber { get; set; }
    public Guid? ProfileId { get; set; }
    public string? GivenName { get; set; }
    public string? FamilyName { get; set; }
    public string? DisplayName { get; set; }
    public DateOnly? Birthdate { get; set; }
    public string? PhoneNumber { get; set; }
    public string? Preferrences { get; set; }

    public string FallbackColor { get; set; } = null!;

    public DateTimeOffset? ActivatedAt { get; set; }
    public DateTimeOffset? SuspendedAt { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
    public DateTimeOffset? DeletedAt { get; set; }
    public DateTimeOffset ResourceCreatedAt { get; set; }
    public DateTimeOffset? ResourceUpdatedAt { get; set; }
    public DateTimeOffset? ResourceDeletedAt { get; set; }
}
