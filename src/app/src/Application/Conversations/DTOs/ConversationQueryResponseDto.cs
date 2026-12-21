using MsgnR.Server.Domain.Conversation;

namespace MsgnR.Server.Services.Conversations.DTOs;

public sealed record ConversationQueryResponseDto(
    ConversationId Id,
    ConversationOwnerId OwnerId,
    GroupId GroupId,
    GroupName GroupName,
    GroupMemberId[] MemberIds,
    int MessageCount
);
