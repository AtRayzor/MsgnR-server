namespace MessageR.Server.Api.Models.HubMessages;

public sealed record CreateConversationCommandMessage(
    string OwnerId,
    string[] MemberIds,
    string GroupName
);
