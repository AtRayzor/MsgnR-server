namespace MessageR.Server.Core.PersistenceModels;

public class Reaction : IDataPersistenceModel<Guid>
{
    public Guid Id { get; set; }
    public Guid MessageId { get; set; }
    public Guid ReactorAccountResourceId { get; set; }
    public virtual Message? Message { get; set; }
    public virtual Account? ReactorAccount { get; set; }
    public string Emoji { get; set; } = null!;
    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
    public DateTimeOffset? DeletedAt { get; set; }
}
