using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Notifications;

namespace MessengeR.Server.Services.Conversations.Messages;

public static class MessageNotificationFactory
{
    extension(MessageRoot root)
    {
        public DispatchedMessageNotificationRequest
            CreateNotificationMessage() =>
            new(root.Id, root.ConversationId);
    }

    extension(IEnumerable<MessageRoot> roots)
    {
        public DispatchedMultipleMessagesNotificationRequest
            CreateNotificationMessageForAll() =>
            new(roots.Select(r => r.Id));
    }
}