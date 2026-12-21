using MsgnR.Server.Api.Bindings;
using MsgnR.Server.Api.Models.Abstract;

namespace MsgnR.Server.Api.Models.Conversations;

public readonly record struct AddMessageReactionCommandParams(
    string ConversationId,
    string MessageId
);

public sealed record AddOrUpdateReactionCommandPayload(string ReactorId, string Symbol);

public sealed record AddMessageReactionCommand(
    AddOrUpdateReactionCommandPayload Payload,
    AddMessageReactionCommandParams Params
)
    : BindableContract<AddMessageReactionCommand>,
        IContractWithParams<AddMessageReactionCommandParams>,
        ICommandContract<AddOrUpdateReactionCommandPayload>;
