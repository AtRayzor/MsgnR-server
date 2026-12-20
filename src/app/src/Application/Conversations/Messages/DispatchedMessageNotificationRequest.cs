using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Notifications;

namespace MessengeR.Server.Services.Conversations.Messages;

public sealed record DispatchedMessageNotificationRequest(
    MessageId MessageId,
    ConversationId ConversationId
) :
    DispatchedNotificationRequest;

public sealed record DispatchedMultipleMessagesNotificationRequest(
    IEnumerable<MessageId> MessageIds
) :
    DispatchedNotificationRequest;