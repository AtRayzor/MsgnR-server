using MessageR.Server.Domain.Conversation;

namespace MessengeR.Server.Services.Conversations.DTOs;

public record ConversationQueryDto(ConversationId ConversationId)
    : IUseCaseQuery<ConversationQueryResponseDto>;
