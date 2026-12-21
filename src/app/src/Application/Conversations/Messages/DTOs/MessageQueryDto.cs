using MsgnR.Server.Domain.Messages;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

public sealed record MessageQueryDto(MessageId Id) : IUseCaseQuery<MessagesQueryResponseDto>;
