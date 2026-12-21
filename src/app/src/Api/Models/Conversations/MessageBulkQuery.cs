using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Conversations;

public sealed record MessageBulkQueryParams(
    string ConversationId,
    long? After,
    long? Start,
    int? Take
);

public sealed record MessageBulkQuery(string AccountId, MessageBulkQueryParams Params)
    : BindableContract<MessageBulkQuery>,
        IContractWithAccountId,
        IQueryContract<MessageBulkQueryParams>;
