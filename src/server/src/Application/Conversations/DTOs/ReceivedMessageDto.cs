using Mediator;
using MessageR.Server.Core.Values;
using MessageR.Server.Domain.Conversation;
using MessengeR.Server.Services.Result;

namespace MessengeR.Server.Services.Conversations.DTOs;

public abstract record ReceivedMessageDto(
    ConversationId ConversationId,
    MessageSenderId SenderId,
    MessageText Text,
    DateTimeOffset SentAt
) : IRequest<UseCaseResult<ReturnedMessageDto>>;

public sealed record ReceivedNewMessageDto(
    ConversationId ConversationId,
    MessageSenderId SenderId,
    MessageText Text,
    DateTimeOffset SentAt
) : ReceivedMessageDto(ConversationId, SenderId, Text, SentAt);

public sealed record ReceivedUpdatedMessageDto(
    ConversationMessageId Id,
    ConversationId ConversationId,
    MessageSenderId SenderId,
    MessageText Text,
    DateTimeOffset SentAt,
    DateTimeOffset EditedAt
) : ReceivedMessageDto(ConversationId, SenderId, Text, SentAt);
