using MsgnR.Server.Domain.Messages;

namespace MsgnR.Server.Services.Conversations.Messages.DTOs;

public sealed record MessageReactionQueryResponseDto(ReactionSymbol Symbol, ReactorId ReactorId);
