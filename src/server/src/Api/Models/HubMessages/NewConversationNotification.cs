namespace MessageR.Server.Api.Models.HubMessages;

public sealed record NewConversationNotification(string ConversationId, string GroupId);
