using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public sealed record DeleteReactionDto(
    ConversationId ConversationId,
    MessageId MessageId,
    ReactorId ReactorId
) : IUseCaseCommand<ReactionsCommandResponseDto>;
