using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Conversations;

public readonly record struct ConversationQueryParams(string ConversationId);

public sealed record ConversationQuery(ConversationQueryParams Params)
    : BindableContract<ConversationQuery>,
        IQueryContract<ConversationQueryParams>;
