using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Services.Conversations.DTOs;

public record ConversationQueryDto(ConversationId ConversationId)
    : IUseCaseQuery<ConversationQueryResponseDto>;
