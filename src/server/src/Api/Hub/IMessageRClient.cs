using MessageR.Server.Api.Models.HubMessages;

namespace MessageR.Server.Api.Hub;

public interface IMessageRClient
{
    Task ConfirmConnectionAsync();
    Task ReceiveMessageAsync(ServerToClientMessage message);
    Task ConfirmAttachedToGroup(string groupId);
    Task ReceiveNewConversationNotification(NewConversationNotification notification);
}
