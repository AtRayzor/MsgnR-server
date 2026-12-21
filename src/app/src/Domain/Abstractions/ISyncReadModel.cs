namespace MsgnR.Server.Domain.Abstractions;

public interface ISyncReadModel : IReadModel
{
    public DateTimeOffset ResourceCreatedAt { get; }
    public DateTimeOffset? ResourceUpdatedAt { get; }
    public DateTimeOffset? ResourceDeletedAt { get; }
}

public interface ISyncReadModel<out TId> : IReadModel<TId>, ISyncReadModel
    where TId : notnull;
