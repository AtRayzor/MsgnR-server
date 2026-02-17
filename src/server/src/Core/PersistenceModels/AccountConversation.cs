namespace MessageR.Server.Core.PersistenceModels;

public class AccountConversation
{
    public Guid AccountResourceId { get; set; }
    public Guid ConversationId { get; set; }
    public virtual Account? Account { get; set; }
    public virtual Conversation? Conversation { get; set; }
}
