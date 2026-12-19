namespace MessageR.Server.Core.PersistenceModels;

public enum AccountRelationshipKind
{
    Contact,
    Block,
}

public class AccountRelationship : ISyncablePersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid AddressBookId { get; set; }
    public Guid AccountId { get; set; }
    public Guid TargetAccountId { get; set; }
    public virtual Account? Account { get; set; }
    public virtual Account? TargetAccount { get; set; }
    public AccountRelationshipKind Kind { get; set; }
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
    public DateTimeOffset? DeletedAt { get; set; }
    public DateTimeOffset ResourceCreatedAt { get; set; }
    public DateTimeOffset? ResourceUpdatedAt { get; set; }
    public DateTimeOffset? ResourceDeletedAt { get; set; }
}
