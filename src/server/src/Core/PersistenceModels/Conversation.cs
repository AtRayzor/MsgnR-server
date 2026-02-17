namespace MessageR.Server.Core.PersistenceModels;

public class Conversation : IDataPersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid OwnerAccountId { get; set; }
    public virtual Account? OwnerAccount { get; set; }
    public virtual ICollection<Message> Messages { get; set; } = [];
    public virtual ICollection<Account> MemberAccounts { get; set; } = [];
    public Guid GroupId { get; set; }
    public string? GroupName { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
}
