using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation;

public sealed record ConversationMessageReadModel(
    ConversationMessageId Id,
    MessageText Text,
    MessageSenderId SenderId,
    DisplayName SenderDisplayName,
    DateTimeOffset SentAt,
    DateTimeOffset? EditedAt = null
) : IReadModel<ConversationMessageId>;
