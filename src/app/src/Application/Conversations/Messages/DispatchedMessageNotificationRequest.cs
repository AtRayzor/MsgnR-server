using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Messages;
using MsgnR.Server.Services.Notifications;

namespace MsgnR.Server.Services.Conversations.Messages;

public sealed record DispatchedMessageNotificationRequest(
    MessageId MessageId,
    ConversationId ConversationId
) : DispatchedNotificationRequest;

public sealed record DispatchedMultipleMessagesNotificationRequest(
    IEnumerable<MessageId> MessageIds
) : DispatchedNotificationRequest;
