using MessageR.Server.Domain.UserConversations;
using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Conversations;

public sealed partial record UserConversationsEndpointQueryModel(string AccountId);

public sealed record UserConversationsEndpointResponseModel(
    string Id,
    string GroupId,
    string? GroupName,
    UserConversationsEndpointResponseModel.LatestMessageModel? LatestMessage
)
{
    public sealed record LatestMessageModel(
        string Id,
        string Text,
        string SenderId,
        string SenderName,
        long SentAt,
        long? EditedAt
    );
}
