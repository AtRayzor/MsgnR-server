using System.Runtime.InteropServices.JavaScript;

namespace MessageR.Server.Core.PersistenceModels;

public class Message : IDataPersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid ConversationId { get; set; }
    public Guid SenderAccountId { get; set; }
    public virtual Conversation? Conversation { get; set; }
    public virtual Account? SenderAccount { get; set; }
    public string Text { get; set; } = null!;
    public DateTimeOffset SentAt { get; set; }
    public DateTimeOffset? EditedAt { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
}
