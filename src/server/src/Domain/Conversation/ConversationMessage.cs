using MessageR.Server.Core;
using MessageR.Server.Core.Values;

namespace MessageR.Server.Domain.Conversation;

public abstract record ConversationMessage(
    ConversationMessageId Id,
    MessageSenderId SenderId,
    MessageText Text,
    DateTimeOffset SentAt
) : IEntity<ConversationMessageId>;

public sealed record NewConversationMessage(
    ConversationMessageId Id,
    MessageSenderId SenderId,
    MessageText Text,
    DateTimeOffset SentAt
) : ConversationMessage(Id, SenderId, Text, SentAt);

public sealed record UpdatedConversationMessage(
    ConversationMessageId Id,
    MessageSenderId SenderId,
    MessageText Text,
    DateTimeOffset SentAt,
    DateTimeOffset EditedAt
) : ConversationMessage(Id, SenderId, Text, SentAt);
