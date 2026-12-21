using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Services.Conversations;

internal static class ConversationNotificationsFactory
{
    extension(ConversationRoot root)
    {
        public DispatchedConversationNotificationRequest CreateNotificationRequest() =>
            new(root.Id);
    }
}
