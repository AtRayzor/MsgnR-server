namespace MessageR.Server.Core.PersistenceModels;

public interface IDatePersistenceModelBase<TId>
    where TId : notnull
{
    public TId Id { get; set; }
}

public interface IDataPersistenceModel<TId> : IDatePersistenceModelBase<TId>, IModelWithTimestamps
    where TId : notnull;

public interface ISyncablePersistenceModel<TId> : IDataPersistenceModel<TId>
    where TId : notnull
{
    public DateTimeOffset ResourceCreatedAt { get; set; }
    public DateTimeOffset? ResourceUpdatedAt { get; set; }
    public DateTimeOffset? ResourceDeletedAt { get; set; }
}

public interface IMaybeClientCreatedResourcePersistenceModel<TId> : IDataPersistenceModel<TId>
    where TId : notnull
{
    string? ClientId { get; set; }
}

public interface IIdempotentPersistenceModel<TId> : ISyncablePersistenceModel<TId>
    where TId : notnull
{
    public string IdempotencyId { get; set; }
}
