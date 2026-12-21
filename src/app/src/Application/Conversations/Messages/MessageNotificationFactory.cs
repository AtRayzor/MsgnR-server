using MsgnR.Server.Domain.Messages;

namespace MsgnR.Server.Services.Conversations.Messages;

public static class MessageNotificationFactory
{
    extension(MessageRoot root)
    {
        public DispatchedMessageNotificationRequest CreateNotificationMessage() =>
            new(root.Id, root.ConversationId);
    }

    extension(IEnumerable<MessageRoot> roots)
    {
        public DispatchedMultipleMessagesNotificationRequest CreateNotificationMessageForAll() =>
            new(roots.Select(r => r.Id));
    }
}
