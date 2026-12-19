using MessageR.Server.Api.Bindings;
using MessageR.Server.Api.Models.Abstract;

namespace MessageR.Server.Api.Models.Conversations;

public readonly record struct AddMessageReactionCommandParams(
    string ConversationId,
    string MessageId
);

public sealed record AddOrUpdateReactionCommandPayload(
    string ReactorId,
    string Symbol
);

public sealed record AddMessageReactionCommand(
    AddOrUpdateReactionCommandPayload Payload,
    AddMessageReactionCommandParams Params
) :
    BindableContract<AddMessageReactionCommand>,
    IContractWithParams<AddMessageReactionCommandParams>,
    ICommandContract<AddOrUpdateReactionCommandPayload>;