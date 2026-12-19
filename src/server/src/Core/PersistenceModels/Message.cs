namespace MessageR.Server.Core.PersistenceModels;

public class Message
    : IIdempotentPersistenceModel<Guid>,
        IMaybeClientCreatedResourcePersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid ConversationId { get; set; }
    public Guid SenderAccountId { get; set; }
    public Guid? ParentId { get; set; }
    public virtual Conversation? Conversation { get; set; }
    public virtual Message? Parent { get; set; }
    public virtual ICollection<Message> Comments { get; set; } = [];
    public virtual Account? SenderAccount { get; set; }
    public virtual ICollection<Image> Photos { get; set; } = [];
    public virtual ICollection<Reaction> Reactions { get; set; } = [];
    public string? ClientId { get; set; }
    public string Text { get; set; } = null!;
    public DateTimeOffset SentAt { get; set; }
    public DateTimeOffset? EditedAt { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
    public DateTimeOffset? DeletedAt { get; set; }
    public required string IdempotencyId { get; set; }
    public DateTimeOffset ResourceCreatedAt { get; set; }
    public DateTimeOffset? ResourceUpdatedAt { get; set; }
    public DateTimeOffset? ResourceDeletedAt { get; set; }
}
