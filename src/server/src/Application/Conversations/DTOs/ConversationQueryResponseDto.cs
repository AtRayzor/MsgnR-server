using MessageR.Server.Domain.Conversation;

namespace MessengeR.Server.Services.Conversations.DTOs;

public sealed record ConversationQueryResponseDto(
    ConversationId Id,
    ConversationOwnerId OwnerId,
    GroupId GroupId,
    GroupName GroupName,
    GroupMemberId[] MemberIds,
    int MessageCount
);
