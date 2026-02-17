namespace MessageR.Server.Api.Models.Conversations;

public sealed record MessagesQueryEndpointResponseModel(
    string Id,
    string Text,
    string SenderId,
    string? SenderName,
    long SentAt,
    long? EditedAt
);
