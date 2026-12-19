using MessageR.Server.Core.Values;

namespace MessageR.Server.Api.Models.Conversations;

public sealed record ConversationQueryResponse(
    string Id,
    string GroupId,
    string OwnerId,
    string? GroupName,
    IEnumerable<string> GroupMemberIds,
    int MessageCount
);
