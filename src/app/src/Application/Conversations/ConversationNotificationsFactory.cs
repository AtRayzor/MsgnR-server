using MessageR.Server.Domain.Conversation;

namespace MessengeR.Server.Services.Conversations;

internal static class ConversationNotificationsFactory
{
    extension(ConversationRoot root)
    {

        public DispatchedConversationNotificationRequest
            CreateNotificationRequest() =>
            new(root.Id);
    }
    
}