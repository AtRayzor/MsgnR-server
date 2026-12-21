using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Conversations;

public sealed record RemoveMessageReactionCommandParams(
    string ConversationId,
    string MessageId,
    string ReactorId
);

public sealed record RemoveMessageReactionCommand(RemoveMessageReactionCommandParams Params)
    : BindableContract<RemoveMessageReactionCommand>,
        IContractWithParams<RemoveMessageReactionCommandParams>;
