using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Conversations;


public sealed record MessageBulkQueryParams(
    string ConversationId,
    long? After,
    long? Start,
    int? Take
);

public sealed record MessageBulkQuery(
    string AccountId,
    MessageBulkQueryParams Params
) : 
    BindableContract<MessageBulkQuery>,
    IContractWithAccountId,
    IQueryContract<MessageBulkQueryParams>;