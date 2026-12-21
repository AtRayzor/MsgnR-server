using MsgnR.Server.Api.Bindings;

namespace MsgnR.Server.Api.Models;

public sealed record SyncQuery(string AccountId, long? AfterTime) : BindableContract<SyncQuery>;
