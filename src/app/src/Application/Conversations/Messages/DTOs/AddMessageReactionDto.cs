using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Messages;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

public sealed record AddOrUpdateReactionDto(
    ConversationId ConversationId,
    MessageId MessageId,
    ReactorId ReactorId,
    ReactionSymbol Symbol
) : IUseCaseCommand<ReactionsCommandResponseDto>;
