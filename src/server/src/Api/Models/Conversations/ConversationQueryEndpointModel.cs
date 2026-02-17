using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Conversations;

public class ConversationQueryEndpointModel
{
    [FromRoute(Name = "id")]
    public required string ConversationId { get; set; }
}

public sealed record ConversationQueryEndpointResponseModel(
    string Id,
    string GroupId,
    string OwnerId,
    string? GroupName,
    string[] GroupMemberIds,
    int MessageCount
);
