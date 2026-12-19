using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Notifications;

namespace MessengeR.Server.Services.Conversations;

public sealed record
    DispatchedConversationNotificationRequest(ConversationId ConversationId)
    : DispatchedNotificationRequest;