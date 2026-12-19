using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Conversations;

public readonly record struct ConversationQueryParams(string ConversationId);

public sealed record ConversationQuery(ConversationQueryParams Params)
    : BindableContract<ConversationQuery>,
        IQueryContract<ConversationQueryParams>;