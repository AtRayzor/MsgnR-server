namespace MsgnR.Server.Api.Models.Conversations;

public sealed record ConversationQueryResponse(
    string Id,
    string GroupId,
    string OwnerId,
    string? GroupName,
    string? GroupFallbackColor,
    IEnumerable<string> GroupMemberIds,
    int MessageCount
);
