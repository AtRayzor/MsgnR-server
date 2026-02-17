namespace MessageR.Server.Api.Models.HubMessages;

public sealed record ClientToServerMessage(
    string? Id,
    string? ConversationId,
    string? TargetUserId,
    string Text,
    long? SentAt,
    long? EditedAt
);
