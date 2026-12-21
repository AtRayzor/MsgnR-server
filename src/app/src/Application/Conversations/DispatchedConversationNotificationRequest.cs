using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Services.Notifications;

namespace MsgnR.Server.Services.Conversations;

public sealed record DispatchedConversationNotificationRequest(ConversationId ConversationId)
    : DispatchedNotificationRequest;
