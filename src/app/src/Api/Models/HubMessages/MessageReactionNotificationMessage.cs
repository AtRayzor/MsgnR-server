using System.Text.Json.Serialization;
using MsgnR.Server.Api.Models.Conversations;

namespace MsgnR.Server.Api.Models.HubMessages;

[JsonConverter(typeof(JsonStringEnumConverter))]
public enum MessageReactionAction
{
    AddOrUpdate,
    Delete,
}

public sealed record MessageReactionsNotificationMessage(
    MessageReactionAction Action,
    string ReactorId,
    string MessageId,
    string? Symbol = null
) : MessageReactionResponse(ReactorId, MessageId, Symbol);
