using MessageR.Server.Api.Bindings;

namespace MessageR.Server.Api.Models;

public closed record SyncWriteCommandPayload;

public closed record SyncWriteCommandPayload<T> : BindableContract<T>
    where T : BindableContract<T>;

public sealed record SyncWriteCommand();
