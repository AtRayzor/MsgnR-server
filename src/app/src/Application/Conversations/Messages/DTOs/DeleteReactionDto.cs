using MsgnR.Server.Domain.Conversation;
using MsgnR.Server.Domain.Messages;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

public sealed record DeleteReactionDto(
    ConversationId ConversationId,
    MessageId MessageId,
    ReactorId ReactorId
) : IUseCaseCommand<ReactionsCommandResponseDto>;
