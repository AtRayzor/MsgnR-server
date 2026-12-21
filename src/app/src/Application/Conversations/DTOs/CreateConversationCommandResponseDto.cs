using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Services.Conversations.DTOs;

public sealed record CreateConversationResponseDto(ConversationId Id, GroupId GroupId);
