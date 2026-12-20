using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Conversations;

public sealed record RemoveMessageReactionCommandParams(
    string ConversationId,
    string MessageId,
    string ReactorId
);

public sealed record RemoveMessageReactionCommand(
    RemoveMessageReactionCommandParams Params
)
    : BindableContract<RemoveMessageReactionCommand>,
        IContractWithParams<RemoveMessageReactionCommandParams>;