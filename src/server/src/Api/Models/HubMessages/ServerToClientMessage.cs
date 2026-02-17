namespace MessageR.Server.Api.Models.HubMessages;

public record ServerToClientMessage(
    string ConversationId,
    string MessageId,
    string SenderDisplayName,
    string Text,
    long SentAt,
    long? EditedAt
);
