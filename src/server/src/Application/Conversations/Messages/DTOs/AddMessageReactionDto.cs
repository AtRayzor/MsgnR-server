using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.DTOs;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public sealed record AddOrUpdateReactionDto(
    ConversationId ConversationId,
    MessageId MessageId,
    ReactorId ReactorId,
    ReactionSymbol Symbol
) : IUseCaseCommand<ReactionsCommandResponseDto>;
