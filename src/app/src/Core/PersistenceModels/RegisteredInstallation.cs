namespace MessageR.Server.Core.PersistenceModels;

public class RegisteredInstallation : IDataPersistenceModel<Guid>
{
    public Guid Id { get; set; }

    public Guid AccountId { get; set; }

    public virtual Account? Account { get; set; }

    public required string InstallationId { get; set; }

    public DateTimeOffset CreatedAt { get; set; }
    public DateTimeOffset? UpdatedAt { get; set; }
    public DateTimeOffset? DeletedAt { get; set; }
}
