using MessageR.Server.Domain.Conversation;

namespace MessengeR.Server.Services.Conversations.DTOs;

public sealed record CreateConversationResponseDto(ConversationId Id, GroupId GroupId);
