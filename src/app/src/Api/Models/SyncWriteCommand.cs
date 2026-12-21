using MsgnR.Server.Api.Bindings;

namespace MsgnR.Server.Api.Models;

public closed record SyncWriteCommandPayload;

public closed record SyncWriteCommandPayload<T> : BindableContract<T>
    where T : BindableContract<T>;

public sealed record SyncWriteCommand();
