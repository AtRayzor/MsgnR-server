using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Conversations;

public readonly record struct MessageQueryParams(string Id);

public sealed record MessageQuery(MessageQueryParams Params)
    : BindableContract<MessageQuery>, IQueryContract<MessageQueryParams>;