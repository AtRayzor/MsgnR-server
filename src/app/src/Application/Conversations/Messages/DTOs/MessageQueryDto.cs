using MessageR.Server.Domain.Conversation;
using MessageR.Server.Domain.Messages;
using MessengeR.Server.Services.Conversations.DTOs;

namespace MessengeR.Server.Services.Conversations.Messages.DTOs;

public sealed record MessageQueryDto(MessageId Id)
    : IUseCaseQuery<MessagesQueryResponseDto>;
