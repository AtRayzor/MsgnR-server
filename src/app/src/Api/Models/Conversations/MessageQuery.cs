using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Conversations;

public readonly record struct MessageQueryParams(string Id);

public sealed record MessageQuery(MessageQueryParams Params)
    : BindableContract<MessageQuery>,
        IQueryContract<MessageQueryParams>;
