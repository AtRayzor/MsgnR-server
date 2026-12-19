using MessageR.Server.Api.Bindings;

namespace MessageR.Server.Api.Models;

public sealed record SyncQuery(string AccountId, long? AfterTime):
    BindableContract<SyncQuery>;
