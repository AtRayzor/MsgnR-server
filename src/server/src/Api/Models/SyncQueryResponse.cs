namespace MessageR.Server.Api.Models;

public sealed record SyncQueryResponse<TModel>(
    IEnumerable<TModel> Created,
    IEnumerable<TModel> Updated,
    IEnumerable<TModel> SoftDeleted
);
