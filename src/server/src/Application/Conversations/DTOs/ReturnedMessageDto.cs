using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;

namespace MessengeR.Server.Services.Conversations.DTOs;

public sealed record ReturnedMessageDto(
    ConversationId ConversationId,
    GroupId GroupId,
    ConversationMessageId MessageId,
    MessageText Text,
    DateTimeOffset SentAt,
    DateTimeOffset? EditedAt,
    DisplayName UserDisplayName,
    MessageSenderId Id
);
