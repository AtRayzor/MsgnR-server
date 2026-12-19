namespace MessageR.Server.Core.PersistenceModels;

public class Image : ISyncablePersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid? AccountId { get; set; }
    public Guid? ConversationId { get; set; }
    public Guid? MessageId { get; set; }
    public virtual Message? Message { get; set; }
    public virtual Account? Account { get; set; }
    public virtual Conversation? Conversation { get; set; }
    public string? FileName { get; set; }
    public string? Extension { get; set; }
    public string? MimeType { get; set; }
    public string? Url { get; set; }
    public string? AltText { get; set; }
    public string? Description { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
    public DateTimeOffset? DeletedAt { get; set; }
    public DateTimeOffset ResourceCreatedAt { get; set; }
    public DateTimeOffset? ResourceUpdatedAt { get; set; }
    public DateTimeOffset? ResourceDeletedAt { get; set; }
}
