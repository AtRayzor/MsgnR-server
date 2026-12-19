using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Conversations;

public sealed record SoftDeleteMessagesSubCommandParms(
    string Id,
    long SoftDeletedAt
);

public sealed record SoftDeleteMessagesSubCommand(
    SoftDeleteMessagesSubCommandParms Params
) : IContractWithParams<SoftDeleteMessagesSubCommandParms>;

public sealed record SoftDeleteMessagesCommand(
    IEnumerable<SoftDeleteMessagesSubCommand> SubCommands
) : BindableContract<SoftDeleteMessagesCommand>;