namespace MessageR.Server.Core.PersistenceModels;

public interface IDatePersistenceModelBase<TId>
    where TId : notnull
{
    public TId Id { get; set; }
}

public interface IDataPersistenceModel<TId> : IDatePersistenceModelBase<TId>, IModelWithTimestamps
    where TId : notnull;
