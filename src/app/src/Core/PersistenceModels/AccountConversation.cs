namespace MessageR.Server.Core.PersistenceModels;

public class AccountConversation
    : IDataPersistenceModel<Guid>,
        IMaybeClientCreatedResourcePersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid AccountResourceId { get; set; }
    public Guid ConversationId { get; set; }
    public virtual Account? Account { get; set; }
    public virtual Conversation? Conversation { get; set; }

    public string? ClientId { get; set; }
    public bool ConversationOwnedByAccount { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
    public DateTimeOffset? DeletedAt { get; set; }
}
