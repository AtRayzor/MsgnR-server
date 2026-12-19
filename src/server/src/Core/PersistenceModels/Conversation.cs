namespace MessageR.Server.Core.PersistenceModels;

public class Conversation
    : ISyncablePersistenceModel<Guid>,
        IMaybeClientCreatedResourcePersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public virtual ICollection<Message> Messages { get; set; } = [];
    public virtual ICollection<Account> MemberAccounts { get; set; } = [];
    public virtual ICollection<AccountConversation> Memberships { get; set; } = [];
    public virtual Image? DisplayPhoto { get; set; }

    public string FallbackColor { get; set; } = null!;

    public Guid GroupId { get; set; }
    public string? GroupName { get; set; }

    public string? ClientId { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
    public DateTimeOffset? DeletedAt { get; set; }
    public DateTimeOffset ResourceCreatedAt { get; set; }
    public DateTimeOffset? ResourceUpdatedAt { get; set; }
    public DateTimeOffset? ResourceDeletedAt { get; set; }
}
