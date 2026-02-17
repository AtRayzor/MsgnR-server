using MessageR.Server.Api.Models.HubMessages;
using MessageR.Server.Core.Utils;
using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Conversations.DTOs;
using Microsoft.AspNetCore.SignalR;

namespace MessageR.Server.Api.Hub;

internal sealed class NotificationService(
    IGroupTracker groupTracker,
    IHubContext<MessageRHub, IMessageRClient> hubContext
)
{
    public async ValueTask SendNotificationsAsync(
        CreateConversationResponseDto dto,
        IEnumerable<GroupMemberId> groupMemberIds
    ) =>
        await SendNotificationsAsync(
            dto.Id.ToBase64(),
            dto.GroupId.ToBase64(),
            [.. groupMemberIds.Select(mId => mId.ToBase64())]
        );

    public async ValueTask SendNotificationsAsync(
        string id,
        string groupId,
        IEnumerable<string> memberIds,
        ServerToClientMessage? serverToClientMessage = null
    )
    {
        var tempGroupId = Guid.CreateVersion7().ToBase64();

        foreach (var memberId in memberIds)
        {
            groupTracker.AddUserToGroup(memberId, groupId);
        }

        foreach (var connectionId in groupTracker.GetActiveGroupConnections(groupId))
        {
            await hubContext.Groups.AddToGroupAsync(connectionId, tempGroupId);
        }

        var tempGroup = hubContext.Clients.Group(tempGroupId);

        await tempGroup.ReceiveNewConversationNotification(
            new NewConversationNotification(id, groupId)
        );

        if (serverToClientMessage is not null)
        {
            await tempGroup.ReceiveMessageAsync(serverToClientMessage);
        }

        foreach (var connectionId in groupTracker.GetActiveGroupConnections(groupId))
        {
            await hubContext.Groups.RemoveFromGroupAsync(connectionId, tempGroupId);
        }
    }
}
