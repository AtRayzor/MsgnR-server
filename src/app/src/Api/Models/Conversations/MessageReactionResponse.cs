namespace MessageR.Server.Api.Models.Conversations;

public abstract record MessageReactionResponse(
    string ReactorId,
    string MessageId,
    string? Symbol = null
);
