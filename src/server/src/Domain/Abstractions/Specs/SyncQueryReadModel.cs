namespace MessageR.Server.Domain;

public sealed record SyncQueryReadModel<TReadModel>(
    IEnumerable<TReadModel> Created,
    IEnumerable<TReadModel> Updated,
    IEnumerable<TReadModel> Deleted
)
    where TReadModel : ISyncReadModel;
